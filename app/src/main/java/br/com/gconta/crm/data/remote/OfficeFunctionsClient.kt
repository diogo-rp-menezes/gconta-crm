package br.com.gconta.crm.data.remote

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

data class OfficeOperationResult(
    val officeId: String,
    val role: String
)

class OfficeFunctionsClient(
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance("us-central1")
) {
    suspend fun createOffice(name: String, cnpj: String = ""): Result<OfficeOperationResult> = try {
        val response = functions.getHttpsCallable("createOffice")
            .call(
                mapOf(
                    "name" to name.trim(),
                    "cnpj" to cnpj.trim()
                )
            )
            .await()
        val data = response.data as? Map<*, *>
            ?: throw IllegalStateException("Resposta inválida ao criar escritório.")
        val officeId = (data["officeId"] as? String).orEmpty()
        val role = (data["role"] as? String).orEmpty().ifBlank { "ADMIN" }
        // Force token refresh so newly assigned Custom Claims (officeId, role) take effect immediately.
        Firebase.auth.currentUser?.getIdToken(true)?.await()
        Result.success(OfficeOperationResult(officeId = officeId, role = role))
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun assignOfficeMember(
        targetUid: String,
        role: String,
        active: Boolean = true
    ): Result<OfficeOperationResult> = try {
        val response = functions.getHttpsCallable("assignOfficeMember")
            .call(
                mapOf(
                    "targetUid" to targetUid.trim(),
                    "role" to role.trim().uppercase(),
                    "active" to active
                )
            )
            .await()
        val data = response.data as? Map<*, *>
            ?: throw IllegalStateException("Resposta inválida ao vincular membro ao escritório.")
        Result.success(
            OfficeOperationResult(
                officeId = (data["officeId"] as? String).orEmpty(),
                role = (data["role"] as? String).orEmpty().ifBlank { role }
            )
        )
    } catch (error: Exception) {
        Result.failure(error)
    }
}
