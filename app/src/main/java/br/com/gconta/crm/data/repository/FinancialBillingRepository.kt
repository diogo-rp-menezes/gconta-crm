package br.com.gconta.crm.data.repository

import android.content.Context
import br.com.gconta.crm.R
import br.com.gconta.crm.core.PixPayloadGenerator
import br.com.gconta.crm.data.model.PaymentTransaction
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

class FinancialBillingRepository(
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

    fun observePayments(userId: String, officeId: String = officeIdProvider()): Flow<List<PaymentTransaction>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("payments")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
            }

    // --- Payments ---

    suspend fun addPaymentTransaction(payment: PaymentTransaction): Result<Unit> {
        var path = "users/unauth/payments"
        return try {
            val uid = requireUserId()
            val cleanClient = payment.clientName.trim()
            val cleanDesc = payment.description.trim()
            require(cleanClient.length in 2..100)
            require(cleanDesc.length in 2..200)
            require(payment.amountBrl > 0.0)

            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("payments").document()
            path = docRef.path
            val pixPayload = if (payment.pixPayload.isBlank()) {
                PixPayloadGenerator.generatePixBrCode(
                    amountBrl = payment.amountBrl,
                    txId = docRef.id.take(12)
                )
            } else {
                payment.pixPayload.take(500)
            }

            val payload = mapOf(
                "userId" to uid,
                "clientId" to payment.clientId.take(128),
                "clientName" to cleanClient,
                "description" to cleanDesc,
                "amountBrl" to payment.amountBrl,
                "method" to payment.method,
                "gatewayProvider" to payment.gatewayProvider,
                "status" to payment.status,
                "externalRef" to payment.externalRef.ifBlank { "GCONTA-${docRef.id.take(8)}" }.take(150),
                "invoiceUrl" to payment.invoiceUrl.take(500),
                "pixPayload" to pixPayload,
                "dueDateEpochMs" to payment.dueDateEpochMs.coerceAtLeast(0L),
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

    suspend fun markPaymentPaid(paymentId: String): Result<Unit> {
        var path = "users/unauth/payments/$paymentId"
        return try {
            val uid = requireUserId()
            path = TenantPathResolver.documentPath(uid, "payments", paymentId, officeIdProvider())
            db.document(path).update(
                mapOf(
                    "status" to "PAID",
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

    suspend fun confirmPaymentPaid(paymentId: String): Result<Unit> =
        markPaymentPaid(paymentId)

    suspend fun deletePayment(paymentId: String): Result<Unit> {
        var path = "users/unauth/payments/$paymentId"
        return try {
            val uid = requireUserId()
            require(paymentId.isNotBlank())
            path = TenantPathResolver.documentPath(uid, "payments", paymentId, officeIdProvider())
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
