package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_quotes")
data class ReadingQuote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: Long = 0,
    val bookTitle: String,
    val bookAuthor: String,
    val quoteText: String,
    val pageNumber: Int? = null,
    val chapter: String = "",
    val dateAdded: Long = System.currentTimeMillis()
)
