package br.com.gconta.crm.data.remote

import android.content.Context
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File

class DriveUploadWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    private val driveService = GoogleDriveService()
    private val queue = DriveUploadQueue(context)

    override fun doWork(): Result {
        val uploadId = inputData.getString("uploadId") ?: return Result.failure()
        val filePath = inputData.getString("filePath") ?: return Result.failure()
        val fileName = inputData.getString("fileName") ?: return Result.failure()
        val mimeType = inputData.getString("mimeType") ?: "application/octet-stream"
        val clientName = inputData.getString("clientName") ?: ""
        val documentTitle = inputData.getString("documentTitle") ?: fileName
        val category = inputData.getString("category") ?: "FISCAL"

        return runBlocking {
            val user = FirebaseAuth.getInstance().currentUser ?: return@runBlocking Result.failure()
            val token = Tasks.await(user.getIdToken(false)).token ?: return@runBlocking Result.failure()
            val file = File(filePath)
            if (!file.exists()) {
                queue.remove(uploadId)
                return@runBlocking Result.failure()
            }
            val bytes = file.readBytes()
            val result = driveService.uploadFile(token, fileName, mimeType, bytes)
            when {
                result.isSuccess -> {
                    queue.remove(uploadId)
                    Result.success()
                }
                else -> {
                    queue.remove(uploadId)
                    Result.failure()
                }
            }
        }
    }
}
