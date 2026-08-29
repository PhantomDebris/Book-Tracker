package com.example.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reading_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["bookId"])]
)
data class ReadingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: Long,
    val bookTitle: String = "",
    val startPage: Int = 0,
    val endPage: Int = 0,
    val pagesRead: Int = (endPage - startPage).coerceAtLeast(0),
    val durationMinutes: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val dateFormatted: String = "",
    val notes: String = "",
    val rating: Float = 0f
) {
    val effectivePagesRead: Int
        get() = if (pagesRead > 0) pagesRead else (endPage - startPage).coerceAtLeast(0)
}
