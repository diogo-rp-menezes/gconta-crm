package br.com.gconta.crm.data.remote

import br.com.gconta.crm.data.model.PaymentTransaction
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

data class AsaasChargeResult(
    val paymentId: String,
    val externalRef: String,
    val pixPayload: String
)

class AsaasFunctionsClient(
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance("us-central1")
) {
    suspend fun isConfigured(): Result<Boolean> = try {
        val response = functions.getHttpsCallable("asaasIntegrationStatus").call().await()
        val data = response.data as? Map<*, *>
            ?: throw IllegalStateException("Resposta invÃ¡lida do serviÃ§o de cobranÃ§a.")
        Result.success(data["ready"] == true)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun createCharge(payment: PaymentTransaction): Result<AsaasChargeResult> = try {
        val response = functions.getHttpsCallable("createAsaasCharge")
            .call(
                mapOf(
                    "paymentId" to payment.id,
                    "clientId" to payment.clientId,
                    "method" to payment.method,
                    "amountBrl" to payment.amountBrl,
                    "description" to payment.description,
                    "dueDateEpochMs" to payment.dueDateEpochMs
                )
            )
            .await()
        val data = response.data as? Map<*, *>
            ?: throw IllegalStateException("Resposta invÃ¡lida do serviÃ§o de cobranÃ§a.")
        Result.success(
            AsaasChargeResult(
                paymentId = data["paymentId"] as? String ?: payment.id,
                externalRef = (data["externalRef"] as? String).orEmpty(),
                pixPayload = (data["pixPayload"] as? String).orEmpty()
            )
        )
    } catch (error: Exception) {
        Result.failure(error)
    }
}
