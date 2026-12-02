package br.com.gconta.crm.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class DriveFileItem(
    val id: String = "",
    val name: String = "",
    val mimeType: String = "",
    val webViewLink: String? = null,
    val size: String? = null
)

@JsonClass(generateAdapter = true)
data class DriveFileListResponse(
    val files: List<DriveFileItem> = emptyList()
)

interface GoogleDriveApi {
    @GET("drive/v3/files")
    suspend fun listFiles(
        @Header("Authorization") bearerToken: String,
        @Query("q") query: String = "trashed = false",
        @Query("fields") fields: String = "files(id,name,mimeType,webViewLink,size)",
        @Query("pageSize") pageSize: Int = 25
    ): Response<DriveFileListResponse>
}

class GoogleDriveService {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val api: GoogleDriveApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GoogleDriveApi::class.java)
    }

    suspend fun fetchDriveFiles(oauthToken: String): Result<List<DriveFileItem>> {
        if (oauthToken.isBlank()) {
            return Result.failure(IllegalArgumentException("OAuth token required"))
        }
        return try {
            val response = api.listFiles("Bearer $oauthToken")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.files)
            } else {
                Result.failure(IllegalStateException("Google Drive API HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun extractDriveFileId(input: String): String {
            val trimmed = input.trim()
            val filePattern = Regex("/d/([a-zA-Z0-9_-]+)")
            val idParamPattern = Regex("[?&]id=([a-zA-Z0-9_-]+)")
            return filePattern.find(trimmed)?.groupValues?.getOrNull(1)
                ?: idParamPattern.find(trimmed)?.groupValues?.getOrNull(1)
                ?: trimmed.take(120)
        }

        fun normalizeDriveUrl(input: String): String {
            val trimmed = input.trim()
            return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else if (trimmed.isNotBlank()) {
                "https://drive.google.com/file/d/${extractDriveFileId(trimmed)}/view"
            } else {
                "https://drive.google.com"
            }
        }
    }
}
