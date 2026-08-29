package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val series: String = "",
    val genre: String = "Fantasy",
    val secondaryGenre: String = "",
    val status: String = ReadingStatus.WANT_TO_READ.name,
    val format: String = BookFormat.PHYSICAL.name,
    val totalPages: Int = 300,
    val currentPage: Int = 0,
    val rating: Float = 0f, // 0.0 to 5.0
    val startDate: String = "",
    val finishDate: String = "",
    val readMonth: String = "",
    val readYear: String = "",
    val isbn: String = "",
    val coverImageUrl: String = "",
    val dateAdded: Long = System.currentTimeMillis(),
    val notes: String = "",
    val review: String = "",
    val favoriteQuotes: String = "",
    val tags: String = "",
    val coverColorIndex: Int = 0,
    val isFavorite: Boolean = false
) {
    val readingStatus: ReadingStatus
        get() = try {
            ReadingStatus.valueOf(status)
        } catch (e: Exception) {
            ReadingStatus.fromString(status)
        }

    val coverUrl: String
        get() = coverImageUrl

    val spineColorIndex: Int
        get() = coverColorIndex

    val pageCount: Int
        get() = totalPages

    val bookFormat: BookFormat
        get() = try {
            BookFormat.valueOf(format)
        } catch (e: Exception) {
            BookFormat.fromString(format)
        }

    val progressPercentage: Float
        get() = if (totalPages > 0) {
            (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

    val progressPercentInt: Int
        get() = (progressPercentage * 100).toInt()

    val isCompleted: Boolean
        get() = readingStatus == ReadingStatus.COMPLETED || (totalPages > 0 && currentPage >= totalPages)

    val isCurrentlyReading: Boolean
        get() = readingStatus == ReadingStatus.READING
}
