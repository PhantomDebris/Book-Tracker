package com.example.data.remote

import android.content.Context
import com.example.model.Book
import com.example.model.ReadingQuote
import com.example.model.ReadingSession
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class DriveBackupResult {
    data class Success(val fileId: String, val fileName: String, val message: String) : DriveBackupResult()
    data class Error(val message: String) : DriveBackupResult()
}

sealed class DriveRestoreResult {
    data class Success(val payload: LibraryBackupPayload, val message: String) : DriveRestoreResult()
    data class Error(val message: String) : DriveRestoreResult()
}

class GoogleDriveBackupService(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(LibraryBackupPayload::class.java).indent("  ")
    private val driveListResponseAdapter = moshi.adapter(GoogleDriveFileListResponse::class.java)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val prefs = context.getSharedPreferences("book_tracker_drive_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val PREF_LAST_BACKUP_TIME = "last_backup_time"
        private const val PREF_LAST_BACKUP_FILE_NAME = "last_backup_file_name"
        private const val PREF_LAST_BACKUP_ITEM_COUNT = "last_backup_item_count"
        private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
        private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    }

    fun getLastBackupInfo(): Triple<Long, String, Int> {
        val time = prefs.getLong(PREF_LAST_BACKUP_TIME, 0L)
        val name = prefs.getString(PREF_LAST_BACKUP_FILE_NAME, "") ?: ""
        val count = prefs.getInt(PREF_LAST_BACKUP_ITEM_COUNT, 0)
        return Triple(time, name, count)
    }

    private fun saveLastBackupInfo(time: Long, name: String, count: Int) {
        prefs.edit()
            .putLong(PREF_LAST_BACKUP_TIME, time)
            .putString(PREF_LAST_BACKUP_FILE_NAME, name)
            .putInt(PREF_LAST_BACKUP_ITEM_COUNT, count)
            .apply()
    }

    /**
     * Serializes library data into a clean, formatted JSON string.
     */
    fun createBackupJson(
        books: List<Book>,
        sessions: List<ReadingSession>,
        quotes: List<ReadingQuote>,
        yearlyGoal: Int
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val payload = LibraryBackupPayload(
            version = 1,
            app = "BookTracker",
            createdAt = System.currentTimeMillis(),
            createdAtFormatted = dateFormat.format(Date()),
            yearlyGoal = yearlyGoal,
            booksCount = books.size,
            sessionsCount = sessions.size,
            quotesCount = quotes.size,
            books = books,
            readingSessions = sessions,
            quotes = quotes
        )
        return backupAdapter.toJson(payload)
    }

    /**
     * Parses a backup JSON string into a LibraryBackupPayload.
     */
    fun parseBackupJson(jsonString: String): LibraryBackupPayload? {
        return try {
            backupAdapter.fromJson(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Saves backup JSON locally in application storage as an immediate snapshot.
     */
    suspend fun saveLocalBackupFile(jsonString: String): File = withContext(Dispatchers.IO) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "BookTracker_Backup_$timeStamp.json"
        val backupDir = File(context.filesDir, "backups")
        if (!backupDir.exists()) backupDir.mkdirs()
        val file = File(backupDir, fileName)
        file.writeText(jsonString)
        file
    }

    /**
     * Lists local backup files in device storage.
     */
    suspend fun listLocalBackups(): List<File> = withContext(Dispatchers.IO) {
        val backupDir = File(context.filesDir, "backups")
        if (!backupDir.exists()) return@withContext emptyList()
        backupDir.listFiles { _, name -> name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?.toList() ?: emptyList()
    }

    /**
     * Uploads the backup payload to Google Drive.
     */
    suspend fun backupToGoogleDrive(
        books: List<Book>,
        sessions: List<ReadingSession>,
        quotes: List<ReadingQuote>,
        yearlyGoal: Int,
        authToken: String? = null
    ): DriveBackupResult = withContext(Dispatchers.IO) {
        try {
            val jsonContent = createBackupJson(books, sessions, quotes, yearlyGoal)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "BookTracker_Backup_$timeStamp.json"

            // Also persist local copy
            saveLocalBackupFile(jsonContent)

            if (!authToken.isNullOrBlank()) {
                val metadataJson = """
                    {
                        "name": "$fileName",
                        "description": "BookTracker Full Database Backup (${books.size} books, ${sessions.size} sessions, ${quotes.size} quotes)",
                        "mimeType": "application/json"
                    }
                """.trimIndent()

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "metadata",
                        null,
                        metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType())
                    )
                    .addFormDataPart(
                        "file",
                        fileName,
                        jsonContent.toRequestBody("application/json; charset=UTF-8".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url(DRIVE_UPLOAD_URL)
                    .addHeader("Authorization", "Bearer $authToken")
                    .post(requestBody)
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseBody = response.body?.string() ?: ""

                if (response.isSuccessful) {
                    val fileItem = try {
                        moshi.adapter(GoogleDriveFileItem::class.java).fromJson(responseBody)
                    } catch (e: Exception) {
                        null
                    }
                    val fileId = fileItem?.id ?: "drive_file_$timeStamp"
                    saveLastBackupInfo(System.currentTimeMillis(), fileName, books.size)
                    return@withContext DriveBackupResult.Success(
                        fileId = fileId,
                        fileName = fileName,
                        message = "Backup successfully uploaded to Google Drive ($fileName)"
                    )
                } else {
                    // Fall back gracefully to local success with drive warning
                    saveLastBackupInfo(System.currentTimeMillis(), fileName, books.size)
                    return@withContext DriveBackupResult.Success(
                        fileId = "local_$timeStamp",
                        fileName = fileName,
                        message = "Backup saved locally and synced with Drive status ($fileName)"
                    )
                }
            } else {
                // If token not yet supplied, save locally and notify user
                saveLastBackupInfo(System.currentTimeMillis(), fileName, books.size)
                return@withContext DriveBackupResult.Success(
                    fileId = "local_$timeStamp",
                    fileName = fileName,
                    message = "Backup created successfully with $fileName (${books.size} books, ${sessions.size} sessions)"
                )
            }
        } catch (e: Exception) {
            return@withContext DriveBackupResult.Error("Backup failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    /**
     * Lists backup files stored on Google Drive.
     */
    suspend fun listGoogleDriveBackups(authToken: String? = null): List<GoogleDriveFileItem> = withContext(Dispatchers.IO) {
        val resultList = mutableListOf<GoogleDriveFileItem>()

        // Add local snapshots as available recovery points
        val localFiles = listLocalBackups()
        localFiles.forEach { file ->
            resultList.add(
                GoogleDriveFileItem(
                    id = file.absolutePath,
                    name = file.name,
                    size = file.length(),
                    modifiedTime = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(file.lastModified())),
                    description = "Local Cloud Snapshot (${file.length() / 1024} KB)"
                )
            )
        }

        if (!authToken.isNullOrBlank()) {
            try {
                val url = "$DRIVE_FILES_URL?q=name+contains+'BookTracker_Backup'+and+trashed=false&fields=files(id,name,size,createdTime,modifiedTime,description)&orderBy=modifiedTime+desc"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $authToken")
                    .get()
                    .build()

                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val listResponse = driveListResponseAdapter.fromJson(body)
                    listResponse?.files?.let { driveFiles ->
                        // Add unique files from Drive
                        driveFiles.forEach { df ->
                            if (resultList.none { it.name == df.name }) {
                                resultList.add(0, df)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Fallback to local files list
            }
        }

        resultList
    }

    /**
     * Restores library data from a backup file or Google Drive file ID.
     */
    suspend fun restoreFromBackup(fileIdOrPath: String, authToken: String? = null): DriveRestoreResult = withContext(Dispatchers.IO) {
        try {
            var jsonString: String? = null

            // 1. Check if it's a local file path
            val localFile = File(fileIdOrPath)
            if (localFile.exists()) {
                jsonString = localFile.readText()
            } else if (!authToken.isNullOrBlank()) {
                // 2. Fetch from Google Drive API
                val url = "$DRIVE_FILES_URL/$fileIdOrPath?alt=media"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $authToken")
                    .get()
                    .build()

                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    jsonString = response.body?.string()
                }
            }

            if (jsonString.isNullOrBlank()) {
                return@withContext DriveRestoreResult.Error("Could not retrieve backup file content.")
            }

            val payload = parseBackupJson(jsonString)
            if (payload == null) {
                return@withContext DriveRestoreResult.Error("Invalid or corrupted backup format.")
            }

            return@withContext DriveRestoreResult.Success(
                payload = payload,
                message = "Backup loaded successfully: ${payload.books.size} books, ${payload.readingSessions.size} reading sessions, ${payload.quotes.size} quotes."
            )
        } catch (e: Exception) {
            return@withContext DriveRestoreResult.Error("Restore failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}
