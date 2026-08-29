package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.Book
import com.example.model.ReadingQuote
import com.example.model.ReadingSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Book::class, ReadingSession::class, ReadingQuote::class], version = 2, exportSchema = false)
abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun readingQuoteDao(): ReadingQuoteDao

    companion object {
        @Volatile
        private var INSTANCE: BookDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): BookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BookDatabase::class.java,
                    "book_tracker_database"
                )
                .addCallback(BookDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class BookDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch {
                        populateDatabase(
                            database.bookDao(),
                            database.readingSessionDao(),
                            database.readingQuoteDao()
                        )
                    }
                }
            }
        }

        suspend fun populateDatabase(
            bookDao: BookDao,
            sessionDao: ReadingSessionDao,
            quoteDao: ReadingQuoteDao
        ) {
            bookDao.insertBooks(SampleData.getSampleBooks())
            sessionDao.insertSessions(SampleData.getSampleReadingSessions())
            quoteDao.insertQuotes(SampleData.getSampleQuotes())
        }
    }
}
