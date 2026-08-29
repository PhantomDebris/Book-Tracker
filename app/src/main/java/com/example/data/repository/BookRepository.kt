package com.example.data.repository

import com.example.data.local.BookDao
import com.example.data.local.ReadingQuoteDao
import com.example.data.local.ReadingSessionDao
import com.example.data.local.SampleData
import com.example.data.remote.BookSearchService
import com.example.data.remote.OnlineBookResult
import com.example.model.Book
import com.example.model.BookFormat
import com.example.model.ReadingQuote
import com.example.model.ReadingSession
import com.example.model.ReadingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.StringReader

class BookRepository(
    private val bookDao: BookDao,
    private val quoteDao: ReadingQuoteDao,
    private val readingSessionDao: ReadingSessionDao,
    private val searchService: BookSearchService = BookSearchService()
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()
    val allQuotes: Flow<List<ReadingQuote>> = quoteDao.getAllQuotes()
    val allReadingSessions: Flow<List<ReadingSession>> = readingSessionDao.getAllSessions()

    fun getBooksByStatus(status: String): Flow<List<Book>> = bookDao.getBooksByStatus(status)

    fun getBookById(id: Long): Flow<Book?> = bookDao.getBookById(id)

    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    fun getQuotesForBook(bookId: Long): Flow<List<ReadingQuote>> = quoteDao.getQuotesForBook(bookId)

    fun getSessionsForBook(bookId: Long): Flow<List<ReadingSession>> = readingSessionDao.getSessionsForBook(bookId)

    suspend fun insertReadingSession(session: ReadingSession): Long = withContext(Dispatchers.IO) {
        readingSessionDao.insertSession(session)
    }

    suspend fun updateReadingSession(session: ReadingSession) = withContext(Dispatchers.IO) {
        readingSessionDao.updateSession(session)
    }

    suspend fun deleteReadingSession(session: ReadingSession) = withContext(Dispatchers.IO) {
        readingSessionDao.deleteSession(session)
    }

    suspend fun deleteReadingSessionById(id: Long) = withContext(Dispatchers.IO) {
        readingSessionDao.deleteSessionById(id)
    }

    suspend fun insertBook(book: Book): Long = withContext(Dispatchers.IO) {
        bookDao.insertBook(book)
    }

    suspend fun updateBook(book: Book) = withContext(Dispatchers.IO) {
        bookDao.updateBook(book)
    }

    suspend fun deleteBook(book: Book) = withContext(Dispatchers.IO) {
        bookDao.deleteBook(book)
    }

    suspend fun deleteBookById(id: Long) = withContext(Dispatchers.IO) {
        bookDao.deleteBookById(id)
    }

    suspend fun updateProgress(bookId: Long, newPage: Int, totalPages: Int) = withContext(Dispatchers.IO) {
        val clampedPage = newPage.coerceAtLeast(0)
        val status = if (totalPages > 0 && clampedPage >= totalPages) {
            ReadingStatus.COMPLETED.name
        } else if (clampedPage > 0) {
            ReadingStatus.READING.name
        } else {
            ReadingStatus.WANT_TO_READ.name
        }
        bookDao.updateProgressAndStatus(bookId, clampedPage, status)
    }

    suspend fun toggleFavorite(bookId: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        bookDao.toggleFavorite(bookId, isFavorite)
    }

    suspend fun insertQuote(quote: ReadingQuote): Long = withContext(Dispatchers.IO) {
        quoteDao.insertQuote(quote)
    }

    suspend fun deleteQuote(id: Long) = withContext(Dispatchers.IO) {
        quoteDao.deleteQuoteById(id)
    }

    suspend fun resetToSampleData() = withContext(Dispatchers.IO) {
        bookDao.clearAllBooks()
        readingSessionDao.clearAllSessions()
        bookDao.insertBooks(SampleData.getSampleBooks())
        readingSessionDao.insertSessions(SampleData.getSampleReadingSessions())
        quoteDao.insertQuotes(SampleData.getSampleQuotes())
    }

    suspend fun restoreFullBackup(payload: com.example.data.remote.LibraryBackupPayload) = withContext(Dispatchers.IO) {
        bookDao.clearAllBooks()
        readingSessionDao.clearAllSessions()
        quoteDao.clearAllQuotes()
        if (payload.books.isNotEmpty()) {
            bookDao.insertBooks(payload.books)
        }
        if (payload.readingSessions.isNotEmpty()) {
            readingSessionDao.insertSessions(payload.readingSessions)
        }
        if (payload.quotes.isNotEmpty()) {
            quoteDao.insertQuotes(payload.quotes)
        }
    }

    suspend fun searchOnlineBooks(query: String): List<OnlineBookResult> {
        return searchService.searchBooks(query)
    }

    suspend fun searchOnlineByIsbn(isbn: String): OnlineBookResult? {
        return searchService.searchByIsbn(isbn)
    }

    suspend fun importFromGoogleSheetUrl(sheetUrl: String): ImportResult = withContext(Dispatchers.IO) {
        try {
            var url = sheetUrl.trim()
            val sheetIdRegex = Regex("/spreadsheets/d/([a-zA-Z0-9-_]+)")
            val match = sheetIdRegex.find(url)
            val sheetId = match?.groups?.get(1)?.value

            val gidRegex = Regex("[?&#]gid=([0-9]+)")
            val gidMatch = gidRegex.find(url)
            val gid = gidMatch?.groups?.get(1)?.value ?: "0"

            val csvExportUrl = if (sheetId != null) {
                "https://docs.google.com/spreadsheets/d/$sheetId/export?format=csv&gid=$gid"
            } else if (url.contains("format=csv")) {
                url
            } else {
                url
            }

            val client = okhttp3.OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .build()

            val request = okhttp3.Request.Builder()
                .url(csvExportUrl)
                .header("User-Agent", "Mozilla/5.0")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext ImportResult(false, 0, "Failed to download sheet (HTTP ${response.code}). Ensure link sharing is 'Anyone with link can view'.")
            }

            val body = response.body?.string() ?: ""
            if (body.isBlank()) {
                return@withContext ImportResult(false, 0, "Downloaded spreadsheet was empty.")
            }

            importFromCsv(body)
        } catch (e: Exception) {
            ImportResult(false, 0, "Network error downloading sheet: ${e.localizedMessage}")
        }
    }

    suspend fun exportToCsv(): String = withContext(Dispatchers.IO) {
        val books = allBooks.first()
        val sb = StringBuilder()
        sb.append("Book Title,Series,Author,Book Type,Primary Genre,Secondary Genre,Status,Pages,Current Page,Start date,End date,Rating,Month,Year,ISBN,Cover URL,Notes,Tags\n")
        for (b in books) {
            val starRating = when {
                b.rating >= 4.8f -> "⭐⭐⭐⭐⭐"
                b.rating >= 3.8f -> "⭐⭐⭐⭐"
                b.rating >= 2.8f -> "⭐⭐⭐"
                b.rating >= 1.8f -> "⭐⭐"
                b.rating > 0f -> "⭐"
                else -> ""
            }
            sb.append(escapeCsv(b.title)).append(",")
            sb.append(escapeCsv(b.series)).append(",")
            sb.append(escapeCsv(b.author)).append(",")
            sb.append(escapeCsv(b.bookFormat.displayName)).append(",")
            sb.append(escapeCsv(b.genre)).append(",")
            sb.append(escapeCsv(b.secondaryGenre)).append(",")
            sb.append(escapeCsv(b.readingStatus.displayName)).append(",")
            sb.append(b.totalPages).append(",")
            sb.append(b.currentPage).append(",")
            sb.append(escapeCsv(b.startDate)).append(",")
            sb.append(escapeCsv(b.finishDate)).append(",")
            sb.append(escapeCsv(starRating.ifEmpty { if (b.rating > 0) "${b.rating}" else "" })).append(",")
            sb.append(escapeCsv(b.readMonth)).append(",")
            sb.append(escapeCsv(b.readYear)).append(",")
            sb.append(escapeCsv(b.isbn)).append(",")
            sb.append(escapeCsv(b.coverImageUrl)).append(",")
            sb.append(escapeCsv(b.notes)).append(",")
            sb.append(escapeCsv(b.tags)).append("\n")
        }
        sb.toString()
    }

    suspend fun importFromCsv(csvContent: String): ImportResult = withContext(Dispatchers.IO) {
        try {
            val reader = BufferedReader(StringReader(csvContent))
            val lines = mutableListOf<List<String>>()
            var line: String? = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    lines.add(parseCsvLine(line))
                }
                line = reader.readLine()
            }

            if (lines.isEmpty()) {
                return@withContext ImportResult(false, 0, "CSV content is empty")
            }

            // Find header line
            var headerIdx = -1
            for (i in lines.indices) {
                val row = lines[i].map { it.trim().lowercase() }
                if (row.any { it.contains("title") || it.contains("book") || it.contains("author") }) {
                    headerIdx = i
                    break
                }
            }

            val hasHeader = headerIdx >= 0
            val header = if (hasHeader) lines[headerIdx].map { it.trim().lowercase().replace("\n", " ") } else emptyList()
            val dataRows = if (hasHeader) lines.drop(headerIdx + 1) else lines

            val titleIdx = if (hasHeader) header.indexOfFirst { it.contains("title") || it.contains("book title") || it.contains("name") } else 0
            val seriesIdx = if (hasHeader) header.indexOfFirst { it.contains("series") || it.contains("saga") || it.contains("universe") } else -1
            val authorIdx = if (hasHeader) header.indexOfFirst { it.contains("author") || it.contains("writer") } else 1
            val typeIdx = if (hasHeader) header.indexOfFirst { it.contains("book type") || it.contains("type") || it.contains("format") } else -1
            val pGenreIdx = if (hasHeader) header.indexOfFirst { it.contains("primary genre") || it == "genre" || it.contains("category") } else 2
            val sGenreIdx = if (hasHeader) header.indexOfFirst { it.contains("secondary genre") || it.contains("subgenre") || it.contains("sub genre") } else -1
            val statusIdx = if (hasHeader) header.indexOfFirst { it.contains("status") || it.contains("state") } else 3
            val totalPagesIdx = if (hasHeader) header.indexOfFirst { it == "pages" || it.contains("total page") || it.contains("page count") || it.contains("pages count") } else 4
            val currentPageIdx = if (hasHeader) header.indexOfFirst { it.contains("current page") || it.contains("page read") || it.contains("progress") } else 5
            val startIdx = if (hasHeader) header.indexOfFirst { it.contains("start") } else -1
            val finishIdx = if (hasHeader) header.indexOfFirst { it.contains("end") || it.contains("finish") || it.contains("date read") } else -1
            val ratingIdx = if (hasHeader) header.indexOfFirst { it.contains("rating") || it.contains("stars") || it.contains("score") } else -1
            val monthIdx = if (hasHeader) header.indexOfFirst { it == "month" || it.contains("read month") } else -1
            val yearIdx = if (hasHeader) header.indexOfFirst { it == "year" || it.contains("read year") } else -1
            val isbnIdx = if (hasHeader) header.indexOfFirst { it.contains("isbn") || it.contains("column 15") } else -1
            val coverIdx = if (hasHeader) header.indexOfFirst { it.contains("cover") || it.contains("image") } else -1
            val notesIdx = if (hasHeader) header.indexOfFirst { it.contains("note") || it.contains("comment") } else -1
            val reviewIdx = if (hasHeader) header.indexOfFirst { it.contains("review") || it.contains("thought") } else -1
            val tagsIdx = if (hasHeader) header.indexOfFirst { it.contains("tag") || it.contains("shelf") || it.contains("shelves") } else -1

            val importedBooks = mutableListOf<Book>()
            var colorCounter = 0

            for (row in dataRows) {
                if (row.isEmpty() || row.all { it.isBlank() }) continue

                val title = if (titleIdx in row.indices && row[titleIdx].isNotBlank()) row[titleIdx].trim() else ""
                if (title.isBlank() || title.equals("Book Title", ignoreCase = true)) continue

                val series = if (seriesIdx in row.indices) row[seriesIdx].trim() else ""
                val author = if (authorIdx in row.indices && row[authorIdx].isNotBlank()) row[authorIdx].trim() else "Unknown Author"
                val rawFormat = if (typeIdx in row.indices) row[typeIdx].trim() else ""
                val formatEnum = BookFormat.fromString(rawFormat)

                val primaryGenre = if (pGenreIdx in row.indices && row[pGenreIdx].isNotBlank()) row[pGenreIdx].trim() else "Fantasy"
                val secondaryGenre = if (sGenreIdx in row.indices) row[sGenreIdx].trim() else ""
                val rawStatus = if (statusIdx in row.indices) row[statusIdx].trim() else ""
                val statusEnum = ReadingStatus.fromString(rawStatus)

                val totalPages = if (totalPagesIdx in row.indices) row[totalPagesIdx].filter { it.isDigit() }.toIntOrNull() ?: 350 else 350
                val currentPage = if (currentPageIdx in row.indices) {
                    row[currentPageIdx].filter { it.isDigit() }.toIntOrNull() ?: if (statusEnum == ReadingStatus.COMPLETED) totalPages else 0
                } else if (statusEnum == ReadingStatus.COMPLETED) totalPages else 0

                val rating = if (ratingIdx in row.indices) {
                    val rawRating = row[ratingIdx].trim()
                    val starCount = rawRating.count { it == '⭐' || it == '★' }
                    if (starCount > 0) {
                        starCount.toFloat()
                    } else {
                        val numRating = rawRating.toFloatOrNull() ?: 0f
                        if (numRating > 5f && numRating <= 10f) numRating / 2f else numRating.coerceIn(0f, 5f)
                    }
                } else 0f

                val startDate = if (startIdx in row.indices) row[startIdx].trim() else ""
                val finishDate = if (finishIdx in row.indices) row[finishIdx].trim() else ""
                val month = if (monthIdx in row.indices) row[monthIdx].trim() else ""
                val year = if (yearIdx in row.indices) row[yearIdx].trim() else ""
                val rawIsbn = if (isbnIdx in row.indices) row[isbnIdx].trim() else ""
                val isbn = if (rawIsbn.equals("ERROR", ignoreCase = true) || rawIsbn.equals("No ISBN", ignoreCase = true)) "" else rawIsbn

                var coverUrl = if (coverIdx in row.indices) row[coverIdx].trim() else ""
                if (coverUrl.contains("ERROR", ignoreCase = true) || coverUrl.contains("No Cover", ignoreCase = true)) {
                    coverUrl = ""
                }
                if (coverUrl.isBlank() && isbn.isNotBlank() && isbn.length >= 10) {
                    coverUrl = "https://covers.openlibrary.org/b/isbn/$isbn-L.jpg"
                }

                val notes = if (notesIdx in row.indices) row[notesIdx].trim() else ""
                val review = if (reviewIdx in row.indices) row[reviewIdx].trim() else ""
                val tags = if (tagsIdx in row.indices) row[tagsIdx].trim() else ""

                val book = Book(
                    id = 0,
                    title = title,
                    author = author,
                    series = series,
                    genre = primaryGenre,
                    secondaryGenre = secondaryGenre,
                    status = statusEnum.name,
                    format = formatEnum.name,
                    totalPages = if (totalPages <= 0) 350 else totalPages,
                    currentPage = currentPage.coerceIn(0, if (totalPages <= 0) 350 else totalPages),
                    rating = rating,
                    startDate = startDate,
                    finishDate = finishDate,
                    readMonth = month,
                    readYear = year,
                    isbn = isbn,
                    coverImageUrl = coverUrl,
                    notes = notes,
                    review = review,
                    tags = tags,
                    coverColorIndex = colorCounter % 8,
                    isFavorite = rating >= 4.5f
                )
                importedBooks.add(book)
                colorCounter++
            }

            if (importedBooks.isNotEmpty()) {
                bookDao.insertBooks(importedBooks)
                ImportResult(true, importedBooks.size, "Successfully imported ${importedBooks.size} books!")
            } else {
                ImportResult(false, 0, "No valid book rows found in CSV")
            }
        } catch (e: Exception) {
            ImportResult(false, 0, "Import failed: ${e.localizedMessage}")
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '\"') {
                    sb.append('\"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString())
                sb.setLength(0)
            } else {
                sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }
}

data class ImportResult(
    val success: Boolean,
    val count: Int,
    val message: String
)
