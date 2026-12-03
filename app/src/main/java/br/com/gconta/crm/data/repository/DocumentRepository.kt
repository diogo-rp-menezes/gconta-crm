package br.com.gconta.crm.data.repository

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.workDataOf
import br.com.gconta.crm.R
import br.com.gconta.crm.data.model.SharedDocument
import br.com.gconta.crm.data.remote.DriveUploadQueue
import br.com.gconta.crm.data.remote.DriveUploadWorker
import br.com.gconta.crm.data.remote.PendingDriveUpload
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
import java.util.concurrent.TimeUnit

class DocumentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val context: Context? = null,
    private val officeIdProvider: () -> String = { "" }
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        context = context.applicationContext
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeDocuments(userId: String, officeId: String = officeIdProvider()): Flow<List<SharedDocument>> =
        TenantPathResolver.rootDoc(db, userId, officeId).collection("shared_documents")
            .snapshots()
            .map { snap ->
                snap.toObjects(SharedDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                throw error
            }

    suspend fun addSharedDocument(doc: SharedDocument): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanClient = doc.clientName.trim()
            val cleanTitle = doc.title.trim()
            require(cleanClient.length in 2..100)
            require(cleanTitle.length in 2..120)

            val docRef = TenantPathResolver.rootDoc(db, uid, officeIdProvider()).collection("shared_documents").document()
            val payload = mapOf(
                "userId" to uid,
                "clientName" to cleanClient,
                "title" to cleanTitle,
                "category" to doc.category,
                "sourceType" to doc.sourceType,
                "driveFileId" to doc.driveFileId.trim().take(200),
                "driveUrl" to doc.driveUrl.trim().take(500),
                "mimeType" to doc.mimeType.trim().take(100),
                "fileSizeBytes" to doc.fileSizeBytes.coerceAtLeast(0L),
                "sharedWithClient" to doc.sharedWithClient,
                "driveSyncStatus" to doc.driveSyncStatus.ifBlank { "PENDING" },
                "driveSyncError" to doc.driveSyncError.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleDocumentSharing(docId: String, sharedWithClient: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            db.document(TenantPathResolver.documentPath(uid, "shared_documents", docId, officeIdProvider())).update(
                mapOf(
                    "sharedWithClient" to sharedWithClient,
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

    suspend fun deleteSharedDocument(docId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            db.document(TenantPathResolver.documentPath(uid, "shared_documents", docId, officeIdProvider())).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun enqueueUpload(
        upload: PendingDriveUpload,
        oauthAccessToken: String = ""
    ): Result<Unit> {
        val appContext = context?.applicationContext
            ?: return Result.failure(IllegalStateException("Application context required for Drive upload"))
        return try {
            DriveUploadQueue(appContext).enqueue(upload)
            val workRequest = OneTimeWorkRequest.Builder(DriveUploadWorker::class.java)
                .setInputData(
                    workDataOf(
                        "uploadId" to upload.id,
                        "documentId" to upload.documentId,
                        "filePath" to upload.filePath,
                        "fileName" to upload.fileName,
                        "mimeType" to upload.mimeType,
                        "clientName" to upload.clientName,
                        "documentTitle" to upload.documentTitle,
                        "category" to upload.category,
                        "officeId" to officeIdProvider(),
                        "oauthAccessToken" to oauthAccessToken
                    )
                )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(appContext)
                .enqueueUniqueWork("drive_upload_${upload.id}", ExistingWorkPolicy.KEEP, workRequest)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
