package br.com.gconta.crm.data.remote

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val PENDING_UPLOADS_KEY = "pending_drive_uploads"

private val Context.driveUploadQueueDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gconta_drive_upload_queue"
)

@JsonClass(generateAdapter = true)
data class PendingDriveUpload(
    val id: String,
    val documentId: String = "",
    val fileName: String,
    val mimeType: String,
    val filePath: String,
    val clientName: String,
    val documentTitle: String,
    val category: String,
    val createdAtMillis: Long
)

internal object DriveUploadQueueSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(
        List::class.java,
        PendingDriveUpload::class.java
    )

    private val adapter: JsonAdapter<List<PendingDriveUpload>> = moshi.adapter(listType)

    fun serializeQueue(items: List<PendingDriveUpload>): String =
        if (items.isEmpty()) "[]" else adapter.toJson(items)

    fun deserializeQueue(json: String): List<PendingDriveUpload> {
        val trimmed = json.trim()
        if (trimmed.isEmpty() || trimmed == "[]") return emptyList()
        return try {
            adapter.fromJson(trimmed) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}

class DriveUploadQueue(context: Context) {
    private val dataStore = context.applicationContext.driveUploadQueueDataStore
    private val pendingKey = stringPreferencesKey(PENDING_UPLOADS_KEY)

    suspend fun enqueue(upload: PendingDriveUpload) {
        dataStore.edit { prefs ->
            val current = prefs[pendingKey] ?: "[]"
            val list = DriveUploadQueueSerializer.deserializeQueue(current)
                .filterNot { it.id == upload.id } + upload
            prefs[pendingKey] = DriveUploadQueueSerializer.serializeQueue(list)
        }
    }

    suspend fun remove(id: String) {
        dataStore.edit { prefs ->
            val current = prefs[pendingKey] ?: "[]"
            val list = DriveUploadQueueSerializer.deserializeQueue(current)
                .filterNot { it.id == id }
            prefs[pendingKey] = DriveUploadQueueSerializer.serializeQueue(list)
        }
    }

    suspend fun getAll(): List<PendingDriveUpload> {
        return dataStore.data.map { prefs ->
            val json = prefs[pendingKey] ?: "[]"
            DriveUploadQueueSerializer.deserializeQueue(json)
        }.first()
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs[pendingKey] = "[]"
        }
    }
}
