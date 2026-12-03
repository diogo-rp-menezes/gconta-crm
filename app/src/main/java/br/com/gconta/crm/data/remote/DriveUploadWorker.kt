package br.com.gconta.crm.data.remote

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.com.gconta.crm.R
import br.com.gconta.crm.data.repository.TenantPathResolver
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.IOException

class DriveUploadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val driveService = GoogleDriveService()
    private val queue = DriveUploadQueue(context.applicationContext)

    override suspend fun doWork(): Result {
        val uploadId = inputData.getString("uploadId") ?: return Result.failure()
        val documentId = inputData.getString("documentId").orEmpty()
        val officeId = inputData.getString("officeId").orEmpty()
        val filePath = inputData.getString("filePath") ?: return Result.failure()
        val fileName = inputData.getString("fileName") ?: return Result.failure()
        val mimeType = inputData.getString("mimeType") ?: "application/octet-stream"
        val oauthAccessToken = inputData.getString("oauthAccessToken").orEmpty()

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (oauthAccessToken.isBlank()) {
            updateDocumentSyncState(
                uid = uid,
                officeId = officeId,
                documentId = documentId,
                status = "FAILED",
                error = "Token OAuth do Google Drive ausente"
            )
            queue.remove(uploadId)
            return Result.failure()
        }

        val file = File(filePath)
        if (!file.exists()) {
            updateDocumentSyncState(
                uid = uid,
                officeId = officeId,
                documentId = documentId,
                status = "FAILED",
                error = "Arquivo local não encontrado"
            )
            queue.remove(uploadId)
            return Result.failure()
        }

        updateDocumentSyncState(
            uid = uid,
            officeId = officeId,
            documentId = documentId,
            status = "UPLOADING",
            error = ""
        )

        val result = try {
            val bytes = file.readBytes()
            driveService.uploadFile(oauthAccessToken, fileName, mimeType, bytes)
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }

        return result.fold(
            onSuccess = { uploaded ->
                val normalizedUrl = GoogleDriveService.normalizeDriveUrl(
                    uploaded.webViewLink?.takeIf { it.isNotBlank() } ?: uploaded.id
                )
                updateDocumentSyncState(
                    uid = uid,
                    officeId = officeId,
                    documentId = documentId,
                    status = "SYNCED",
                    error = "",
                    driveFileId = uploaded.id,
                    driveUrl = normalizedUrl
                )
                queue.remove(uploadId)
                Result.success()
            },
            onFailure = { error ->
                val message = (error.localizedMessage ?: "Falha no upload para o Google Drive").take(500)
                if (isTransientError(error) && runAttemptCount < MAX_RETRY_ATTEMPTS) {
                    updateDocumentSyncState(
                        uid = uid,
                        officeId = officeId,
                        documentId = documentId,
                        status = "PENDING",
                        error = message
                    )
                    Result.retry()
                } else {
                    updateDocumentSyncState(
                        uid = uid,
                        officeId = officeId,
                        documentId = documentId,
                        status = "FAILED",
                        error = message
                    )
                    queue.remove(uploadId)
                    Result.failure()
                }
            }
        )
    }

    private fun isTransientError(error: Throwable): Boolean {
        if (error is IOException) return true
        val msg = error.message.orEmpty()
        return msg.contains("HTTP 5") || msg.contains("HTTP 429")
    }

    private suspend fun updateDocumentSyncState(
        uid: String?,
        officeId: String,
        documentId: String,
        status: String,
        error: String,
        driveFileId: String? = null,
        driveUrl: String? = null
    ) {
        if (uid.isNullOrBlank() || documentId.isBlank()) return
        try {
            val db = FirebaseFirestore.getInstance(
                applicationContext.getString(R.string.firestore_database_id)
            )
            val updates = mutableMapOf<String, Any>(
                "driveSyncStatus" to status,
                "driveSyncError" to error.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!driveFileId.isNullOrBlank()) {
                updates["driveFileId"] = driveFileId.take(200)
            }
            if (!driveUrl.isNullOrBlank()) {
                updates["driveUrl"] = driveUrl.take(500)
            }
            TenantPathResolver.rootDoc(db, uid, officeId)
                .collection("shared_documents").document(documentId)
                .update(updates)
                .await()
        } catch (_: Exception) {
            // Best-effort status update; Worker outcome still reflects upload result.
        }
    }

    private companion object {
        const val MAX_RETRY_ATTEMPTS = 3
    }
}
