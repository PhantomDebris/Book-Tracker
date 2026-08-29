package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.ReadingQuote
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingQuoteDao {
    @Query("SELECT * FROM reading_quotes ORDER BY dateAdded DESC")
    fun getAllQuotes(): Flow<List<ReadingQuote>>

    @Query("SELECT * FROM reading_quotes WHERE bookId = :bookId ORDER BY dateAdded DESC")
    fun getQuotesForBook(bookId: Long): Flow<List<ReadingQuote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: ReadingQuote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotes(quotes: List<ReadingQuote>): List<Long>

    @Delete
    suspend fun deleteQuote(quote: ReadingQuote)

    @Query("DELETE FROM reading_quotes WHERE id = :id")
    suspend fun deleteQuoteById(id: Long)

    @Query("DELETE FROM reading_quotes")
    suspend fun clearAllQuotes()
}
