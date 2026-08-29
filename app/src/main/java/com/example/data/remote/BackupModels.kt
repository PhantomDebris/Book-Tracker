package com.example.data.remote

import com.example.model.Book
import com.example.model.ReadingQuote
import com.example.model.ReadingSession
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LibraryBackupPayload(
    @Json(name = "version") val version: Int = 1,
    @Json(name = "app") val app: String = "BookTracker",
    @Json(name = "createdAt") val createdAt: Long = System.currentTimeMillis(),
    @Json(name = "createdAtFormatted") val createdAtFormatted: String = "",
    @Json(name = "yearlyGoal") val yearlyGoal: Int = 20,
    @Json(name = "booksCount") val booksCount: Int = 0,
    @Json(name = "sessionsCount") val sessionsCount: Int = 0,
    @Json(name = "quotesCount") val quotesCount: Int = 0,
    @Json(name = "books") val books: List<Book> = emptyList(),
    @Json(name = "readingSessions") val readingSessions: List<ReadingSession> = emptyList(),
    @Json(name = "quotes") val quotes: List<ReadingQuote> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GoogleDriveFileItem(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "size") val size: Long? = null,
    @Json(name = "createdTime") val createdTime: String? = null,
    @Json(name = "modifiedTime") val modifiedTime: String? = null,
    @Json(name = "description") val description: String? = null
)

@JsonClass(generateAdapter = true)
data class GoogleDriveFileListResponse(
    @Json(name = "files") val files: List<GoogleDriveFileItem>? = emptyList()
)
