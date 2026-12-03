package br.com.gconta.crm.data.remote

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.File

private const val PENDING_UPLOADS_KEY = "pending_drive_uploads"

data class PendingDriveUpload(
    val id: String,
    val fileName: String,
    val mimeType: String,
    val filePath: String,
    val clientName: String,
    val documentTitle: String,
    val category: String,
    val createdAtMillis: Long
)

class DriveUploadQueue(private val context: Context) {
    private val dataStore = DataStoreFactory.create<Preferences>(
        serializer = PreferencesSerializer as Serializer<Preferences>,
        produceFile = { File(context.filesDir, "gconta_drive_upload_queue.preferences_pb") }
    )
    private val pendingKey = stringPreferencesKey(PENDING_UPLOADS_KEY)

    suspend fun enqueue(upload: PendingDriveUpload) {
        dataStore.edit { prefs ->
            val current = prefs[pendingKey] ?: "[]"
            val list = current.serializedFromJson() + upload
            prefs[pendingKey] = list.serializedToJson()
        }
    }

    suspend fun remove(id: String) {
        dataStore.edit { prefs ->
            val current = prefs[pendingKey] ?: "[]"
            val list = current.serializedFromJson()
                .filter { it.id != id }
            prefs[pendingKey] = list.serializedToJson()
        }
    }

    suspend fun getAll(): List<PendingDriveUpload> {
        return dataStore.data.map<Preferences, List<PendingDriveUpload>> { prefs ->
            val json = prefs[pendingKey] ?: "[]"
            json.serializedFromJson()
        }.first()
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs[pendingKey] = "[]"
        }
    }

    private companion object {
        private fun List<PendingDriveUpload>.serializedToJson(): String =
            buildString {
                append('[')
                joinToString(
                    separator = ",",
                    prefix = "",
                    postfix = "",
                    transform = { item ->
                        """{"id":"${item.id}","fileName":"${item.fileName}","mimeType":"${item.mimeType}","filePath":"${item.filePath}","clientName":"${item.clientName}","documentTitle":"${item.documentTitle}","category":"${item.category}","createdAtMillis":${item.createdAtMillis}}"""
                    }
                )
                append(']')
            }

        private fun String.serializedFromJson(): List<PendingDriveUpload> {
            val trimmed = trim()
            if (trimmed == "[]" || trimmed.isEmpty()) return emptyList()
            // Minimal JSON parsing without external dependencies
            val items = mutableListOf<PendingDriveUpload>()
            val content = trimmed.removeSurrounding("[", "]")
            val parts = content.split("},")
            parts.forEachIndexed { index, part ->
                val clean = if (index < parts.size - 1) part + "}" else part
                val id = extractString(clean, "id")
                val fileName = extractString(clean, "fileName")
                val mimeType = extractString(clean, "mimeType")
                val filePath = extractString(clean, "filePath")
                val clientName = extractString(clean, "clientName")
                val documentTitle = extractString(clean, "documentTitle")
                val category = extractString(clean, "category")
                val createdAtMillis = extractLong(clean, "createdAtMillis")
                items.add(
                    PendingDriveUpload(
                        id = id,
                        fileName = fileName,
                        mimeType = mimeType,
                        filePath = filePath,
                        clientName = clientName,
                        documentTitle = documentTitle,
                        category = category,
                        createdAtMillis = createdAtMillis
                    )
                )
            }
            return items
        }

        private fun extractString(json: String, key: String): String {
            val pattern = "\"$key\":\"([^\"]*)\""
            return Regex(pattern).find(json)?.groupValues?.getOrNull(1) ?: ""
        }

        private fun extractLong(json: String, key: String): Long {
            val pattern = "\"$key\":(\\d+)"
            return Regex(pattern).find(json)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
        }
    }
}
