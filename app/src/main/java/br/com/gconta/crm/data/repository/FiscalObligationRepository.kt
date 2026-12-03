package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.data.model.TaxDeadline
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FiscalObligationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val officeIdProvider: () -> String = { "" }
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- Real-time Streams ---

    fun observeDeadlines(userId: String, officeId: String = officeIdProvider()): Flow<List<TaxDeadline>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("tax_deadlines")
            .snapshots()
            .map { snap ->
                snap.toObjects(TaxDeadline::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
            }

    // --- Tax Deadlines ---

    suspend fun addTaxDeadline(deadline: TaxDeadline): Result<Unit> {
        var path = "users/unauth/tax_deadlines"
        return try {
            val uid = requireUserId()
            val cleanClient = deadline.clientName.trim()
            val cleanCode = deadline.obligationCode.trim()
            require(cleanClient.length in 2..100) { "Client name must be 2..100 chars" }
            require(cleanCode.length in 2..30) { "Obligation code must be 2..30 chars" }

            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("tax_deadlines").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "clientName" to cleanClient,
                "obligationCode" to cleanCode,
                "description" to deadline.description.trim().take(500),
                "dueDateEpochMs" to deadline.dueDateEpochMs.coerceAtLeast(1L),
                "amountBrl" to deadline.amountBrl.coerceAtLeast(0.0),
                "status" to deadline.status,
                "alertSent" to deadline.alertSent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeadlineStatus(deadlineId: String, status: String, alertSent: Boolean): Result<Unit> {
        var path = "users/unauth/tax_deadlines/$deadlineId"
        return try {
            val uid = requireUserId()
            require(deadlineId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "tax_deadlines", deadlineId, officeIdProvider())
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "alertSent" to alertSent,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markDeadlineFiled(deadlineId: String): Result<Unit> =
        updateDeadlineStatus(deadlineId, "FILED", false)

    suspend fun deleteTaxDeadline(deadlineId: String): Result<Unit> {
        var path = "users/unauth/tax_deadlines/$deadlineId"
        return try {
            val uid = requireUserId()
            require(deadlineId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "tax_deadlines", deadlineId, officeIdProvider())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
