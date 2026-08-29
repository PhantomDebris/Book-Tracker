package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.ReadingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {
    @Query("SELECT * FROM reading_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<ReadingSession>>

    @Query("SELECT * FROM reading_sessions WHERE bookId = :bookId ORDER BY date DESC")
    fun getSessionsForBook(bookId: Long): Flow<List<ReadingSession>>

    @Query("SELECT * FROM reading_sessions WHERE id = :id LIMIT 1")
    fun getSessionById(id: Long): Flow<ReadingSession?>

    @Query("SELECT SUM(pagesRead) FROM reading_sessions")
    fun getTotalPagesLogged(): Flow<Int?>

    @Query("SELECT SUM(durationMinutes) FROM reading_sessions")
    fun getTotalMinutesLogged(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ReadingSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ReadingSession>): List<Long>

    @Update
    suspend fun updateSession(session: ReadingSession)

    @Delete
    suspend fun deleteSession(session: ReadingSession)

    @Query("DELETE FROM reading_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM reading_sessions WHERE bookId = :bookId")
    suspend fun deleteSessionsForBook(bookId: Long)

    @Query("DELETE FROM reading_sessions")
    suspend fun clearAllSessions()
}
