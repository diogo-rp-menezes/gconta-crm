package br.com.gconta.crm.data.repository

import android.util.Log
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.model.TaxDeadline
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

data class BotChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Metadata of a persisted AI support conversation.
 * The full transcript lives in the `messages` subcollection of the session document.
 */
data class ChatSession(
    val id: String,
    val title: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val messageCount: Int
)

class AiSupportRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-2.5-flash",
            systemInstruction = content {
                text(
                    "You are GConta CRM's 24/7 Accounting & Technical Support AI Specialist. " +
                        "Help accounting firm staff and business clients with Brazilian tax obligations " +
                        "(DAS, Simples Nacional, DCTF, SPED, IRPJ, CSLL, FGTS, eSocial, ISS), " +
                        "Google Drive document sharing, PIX/Boleto/API payments, TOTP 2FA setup, " +
                        "RBAC access roles, PDF/CSV/Excel report exports, and LGPD/GDPR compliance. " +
                        "When live workspace summary context is provided, reference it accurately. " +
                        "Always reply concisely, clearly, and in the same language as the user's message " +
                        "(Portuguese, English, or Spanish). Remind users to consult their assigned CPA for binding tax filings."
                )
            }
        )
    }

    /**
     * Builds a compact, human-readable snapshot of the signed-in workspace straight from
     * Firestore so the AI assistant can reason about real clients, deadlines and payments.
     * Returns an empty string when there is no data or when the read fails.
     */
    suspend fun buildIntelligentContext(userId: String, officeId: String = ""): String {
        val targetUserId = resolveContextUserId(userId)
        if (targetUserId.isBlank()) return ""
        return try {
            withTimeout(CONTEXT_TIMEOUT_MS) {
                val userRef = TenantPathResolver.rootDoc(db, targetUserId, officeId)
                val clients = userRef.collection("clients").get().await()
                    .toObjects(ClientRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val deadlines = userRef.collection("tax_deadlines").get().await()
                    .toObjects(TaxDeadline::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val payments = userRef.collection("payments").get().await()
                    .toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val documents = userRef.collection("shared_documents").get().await()
                    .toObjects(SharedDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

                val activeClients = clients.count { it.active }
                val urgentDeadlines = deadlines.filter {
                    it.status == STATUS_URGENT || it.status == STATUS_OVERDUE
                }
                val pendingPayments = payments.count {
                    it.status == STATUS_PENDING || it.status == STATUS_OVERDUE
                }
                val sharedDocuments = documents.size

                if (activeClients == 0 && urgentDeadlines.isEmpty() &&
                    pendingPayments == 0 && sharedDocuments == 0
                ) {
                    ""
                } else {
                    val deadlineSummary = if (urgentDeadlines.isEmpty()) {
                        "nenhum"
                    } else {
                        val visible = urgentDeadlines.take(MAX_DEADLINES_IN_CONTEXT)
                        val hidden = urgentDeadlines.size - visible.size
                        val listed = visible.joinToString("; ") { deadline ->
                            val code = deadline.obligationCode.ifBlank { "Obrigação" }
                            val client = deadline.clientName.ifBlank { "Cliente" }
                            "$code ($client: ${deadline.status})"
                        }
                        if (hidden > 0) "$listed; +$hidden outros" else listed
                    }
                    "Clientes ativos: $activeClients; " +
                        "Prazos urgentes/vencidos: $deadlineSummary; " +
                        "Faturas pendentes: $pendingPayments; " +
                        "Documentos compartilhados: $sharedDocuments"
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Timed out while building the intelligent AI context", e)
            ""
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to build the intelligent AI context", e)
            ""
        }
    }

    private fun resolveContextUserId(userId: String): String {
        val requested = userId.trim()
        val signedIn = auth.currentUser?.uid?.trim().orEmpty()
        return when {
            requested.isNotBlank() && signedIn.isNotBlank() && requested != signedIn -> {
                Log.w(TAG, "Skipping AI context: requested user does not match the signed-in user")
                ""
            }
            requested.isNotBlank() -> requested
            else -> signedIn
        }
    }

    /**
     * Resolves the owner used for every chat session operation.
     * Only the currently signed-in user can own a session, so a session can never be
     * read, written or deleted under another tenant.
     */
    private fun resolveSessionUserId(requestedUserId: String): String? {
        val signedIn = auth.currentUser?.uid?.trim().orEmpty()
        if (signedIn.isBlank()) return null
        val requested = requestedUserId.trim()
        if (requested.isNotBlank() && requested != signedIn) {
            Log.w(TAG, "Skipping chat session operation: requested user does not match the signed-in user")
            return null
        }
        return signedIn
    }

    /**
     * Persists a chat session and its transcript under
     * `users/{userId}/chat_sessions/{sessionId}/messages/{messageId}`.
     */
    suspend fun saveSession(
        sessionId: String,
        title: String,
        messages: List<BotChatMessage>
    ): Result<Unit> = safeSessionResult("saveSession") {
        val userId = auth.currentUser?.uid?.trim().orEmpty()
        if (userId.isBlank()) {
            throw IllegalStateException("No signed-in user available for chat session persistence.")
        }
        val cleanSessionId = sessionId.trim()
        if (cleanSessionId.isBlank()) {
            throw IllegalArgumentException("sessionId must not be blank.")
        }

        val sessionRef = db.collection("users").document(userId)
            .collection(CHAT_SESSIONS_COLLECTION).document(cleanSessionId)
        val now = System.currentTimeMillis()
        val createdAtMs = sessionRef.get().await().getLong("createdAtMs") ?: now

        val batch = db.batch()
        batch.set(
            sessionRef,
            mapOf(
                "id" to cleanSessionId,
                "title" to title.trim().ifBlank { DEFAULT_SESSION_TITLE },
                "createdAtMs" to createdAtMs,
                "updatedAtMs" to now,
                "messageCount" to messages.size
            )
        )
        val messagesRef = sessionRef.collection(CHAT_MESSAGES_COLLECTION)
        messages.forEach { message ->
            batch.set(
                messagesRef.document(message.id),
                mapOf(
                    "id" to message.id,
                    "isUser" to message.isUser,
                    "text" to message.text,
                    "timestampMs" to message.timestampMs
                )
            )
        }
        batch.commit().awaitCompletion()
    }

    /**
     * Lists the persisted sessions of the signed-in user, most recently updated first.
     */
    suspend fun loadSessions(userId: String): Result<List<ChatSession>> =
        safeSessionResult("loadSessions") {
            val targetUserId = resolveSessionUserId(userId)
                ?: throw IllegalStateException("No signed-in user available for chat session listing.")
            db.collection("users").document(targetUserId)
                .collection(CHAT_SESSIONS_COLLECTION)
                .get().await()
                .documents
                .map { doc ->
                    ChatSession(
                        id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
                        title = doc.getString("title")?.takeIf { it.isNotBlank() } ?: DEFAULT_SESSION_TITLE,
                        createdAtMs = doc.getLong("createdAtMs") ?: 0L,
                        updatedAtMs = doc.getLong("updatedAtMs") ?: 0L,
                        messageCount = doc.getLong("messageCount")?.toInt() ?: 0
                    )
                }
                .sortedByDescending { it.updatedAtMs }
        }

    /**
     * Loads the transcript of a single session, ordered by message timestamp.
     */
    suspend fun loadSessionMessages(
        userId: String,
        sessionId: String
    ): Result<List<BotChatMessage>> = safeSessionResult("loadSessionMessages") {
        val targetUserId = resolveSessionUserId(userId)
            ?: throw IllegalStateException("No signed-in user available for chat session loading.")
        val cleanSessionId = sessionId.trim()
        if (cleanSessionId.isBlank()) {
            throw IllegalArgumentException("sessionId must not be blank.")
        }
        db.collection("users").document(targetUserId)
            .collection(CHAT_SESSIONS_COLLECTION).document(cleanSessionId)
            .collection(CHAT_MESSAGES_COLLECTION)
            .get().await()
            .documents
            .map { doc ->
                BotChatMessage(
                    id = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id,
                    isUser = doc.getBoolean("isUser") ?: false,
                    text = doc.getString("text").orEmpty(),
                    timestampMs = doc.getLong("timestampMs") ?: 0L
                )
            }
            .sortedBy { it.timestampMs }
    }

    /**
     * Deletes a session and its transcript. Firestore does not cascade subcollection
     * deletes, so the messages are removed explicitly before the session document.
     */
    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> =
        safeSessionResult("deleteSession") {
            val targetUserId = resolveSessionUserId(userId)
                ?: throw IllegalStateException("No signed-in user available for chat session deletion.")
            val cleanSessionId = sessionId.trim()
            if (cleanSessionId.isBlank()) {
                throw IllegalArgumentException("sessionId must not be blank.")
            }
            val sessionRef = db.collection("users").document(targetUserId)
                .collection(CHAT_SESSIONS_COLLECTION).document(cleanSessionId)
            val messageDocs = sessionRef.collection(CHAT_MESSAGES_COLLECTION).get().await().documents
            if (messageDocs.isNotEmpty()) {
                val batch = db.batch()
                messageDocs.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().awaitCompletion()
            }
            sessionRef.delete().awaitCompletion()
        }

    /**
     * Builds quick prompts driven by the workspace alerts: urgent/overdue tax deadlines
     * and pending payments. Returns an empty list when there is nothing actionable.
     */
    suspend fun getAlertBasedQuickPrompts(userId: String): List<String> {
        val targetUserId = resolveContextUserId(userId)
        if (targetUserId.isBlank()) return emptyList()
        return try {
            withTimeout(CONTEXT_TIMEOUT_MS) {
                val userRef = db.collection("users").document(targetUserId)
                val deadlines = userRef.collection("tax_deadlines").get().await()
                    .toObjects(TaxDeadline::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val payments = userRef.collection("payments").get().await()
                    .toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

                val hasUrgentDeadlines = deadlines.any {
                    it.status == STATUS_URGENT || it.status == STATUS_OVERDUE
                }
                val hasPendingPayments = payments.any {
                    it.status == STATUS_PENDING || it.status == STATUS_OVERDUE
                }

                buildList {
                    if (hasUrgentDeadlines) {
                        add(PROMPT_REGULARIZE_DEADLINES)
                        add(PROMPT_DAS_OVERDUE)
                    }
                    if (hasPendingPayments) {
                        add(PROMPT_SETTLE_INVOICES)
                        add(PROMPT_PAYMENT_STATUS)
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Timed out while building alert-based quick prompts", e)
            emptyList()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to build alert-based quick prompts", e)
            emptyList()
        }
    }

    private suspend fun <T> safeSessionResult(
        operation: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Chat session operation failed: $operation", e)
        Result.failure(e)
    }

    /** Awaits a write task that resolves without a payload. */
    private suspend fun Task<Void>.awaitCompletion() {
        await()
    }

    private suspend fun resolveEffectiveContext(
        workspaceContextSummary: String,
        userId: String,
        officeId: String = ""
    ): String {
        val provided = workspaceContextSummary.trim()
        if (userId.isBlank()) return provided
        val intelligent = buildIntelligentContext(userId, officeId)
        return when {
            intelligent.isBlank() -> provided
            provided.isBlank() -> intelligent
            else -> "$provided | $intelligent"
        }
    }

    fun streamSupportReply(
        prompt: String,
        history: List<BotChatMessage>,
        languageCode: String,
        workspaceContextSummary: String = "",
        userId: String = "",
        officeId: String = ""
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(8).map { msg ->
            content(if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }
        val chat = model.startChat(history = chatHistory)
        val langHint = when (languageCode) {
            "en" -> "[Respond in English]"
            "es" -> "[Responde en español]"
            else -> "[Responda em português]"
        }
        val effectiveContext = resolveEffectiveContext(workspaceContextSummary, userId, officeId)
        val contextBlock = if (effectiveContext.isNotBlank()) {
            "\n[Live CRM Context: $effectiveContext]\n"
        } else {
            " "
        }
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                chat.sendMessageStream("$langHint$contextBlock$prompt").collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Model returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI support streaming timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI support streaming failed", e)
            throw e
        }
    }

    private companion object {
        const val TAG = "AiSupportRepo"
        const val CONTEXT_TIMEOUT_MS = 15_000L
        const val MAX_DEADLINES_IN_CONTEXT = 5
        const val STATUS_URGENT = "URGENT"
        const val STATUS_OVERDUE = "OVERDUE"
        const val STATUS_PENDING = "PENDING"
        const val CHAT_SESSIONS_COLLECTION = "chat_sessions"
        const val CHAT_MESSAGES_COLLECTION = "messages"
        const val DEFAULT_SESSION_TITLE = "Sessão sem título"
        const val PROMPT_REGULARIZE_DEADLINES = "Como regularizar prazos fiscais vencidos?"
        const val PROMPT_DAS_OVERDUE = "Qual o procedimento para DAS em atraso?"
        const val PROMPT_SETTLE_INVOICES = "Como quitar faturas pendentes?"
        const val PROMPT_PAYMENT_STATUS = "Qual o status dos meus pagamentos?"
    }
}
