package br.com.gconta.crm.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

data class BotChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

class AiSupportRepository {
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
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

    fun streamSupportReply(
        prompt: String,
        history: List<BotChatMessage>,
        languageCode: String,
        workspaceContextSummary: String = ""
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(8).map { msg ->
            content(if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }
        val chat = model.startChat(history = chatHistory)
        val langHint = when (languageCode) {
            "en" -> "[Respond in English]"
            "es" -> "[Responde en espaÃ±ol]"
            else -> "[Responda em portuguÃªs]"
        }
        val contextBlock = if (workspaceContextSummary.isNotBlank()) {
            "\n[Live CRM Context: $workspaceContextSummary]\n"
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
    }
}
