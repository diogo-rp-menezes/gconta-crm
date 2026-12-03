package br.com.gconta.crm.data.remote

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String) : DriveAuthOutcome
    data class NeedsConsent(val intentSender: IntentSender) : DriveAuthOutcome
    data class Failed(val message: String) : DriveAuthOutcome
}

object GoogleDriveAuthHelper {
    const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

    suspend fun requestDriveAuthorization(context: Context): DriveAuthOutcome {
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
                .build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()

            val pendingIntent = result.pendingIntent
            val token = result.accessToken
            when {
                result.hasResolution() && pendingIntent != null ->
                    DriveAuthOutcome.NeedsConsent(pendingIntent.intentSender)
                !token.isNullOrBlank() ->
                    DriveAuthOutcome.Authorized(token)
                else ->
                    DriveAuthOutcome.Failed("Não foi possível obter o token OAuth do Google Drive.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DriveAuthOutcome.Failed(e.localizedMessage ?: "Falha na autorização do Google Drive.")
        }
    }

    fun extractTokenFromConsentResult(context: Context, data: Intent?): String? {
        if (data == null) return null
        return try {
            Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
                .accessToken
        } catch (_: Exception) {
            null
        }
    }
}
