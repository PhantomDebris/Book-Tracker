package com.example.data.remote

import com.example.data.remote.api.GoogleBooksApiService
import com.example.data.remote.api.OpenLibraryApiService
import com.example.data.remote.model.GoogleBookVolumeDto
import com.example.data.remote.model.OpenLibraryDocDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class OnlineBookResult(
    val title: String,
    val author: String,
    val totalPages: Int,
    val isbn: String = "",
    val coverImageUrl: String = "",
    val description: String = "",
    val genre: String = "",
    val secondaryGenre: String = "",
    val series: String = "",
    val publishedYear: String = "",
    val publisher: String = ""
)

/**
 * Service using Retrofit to fetch book metadata (cover, page count, genres, etc.)
 * from external APIs including Google Books API and Open Library API.
 */
class BookSearchService(
    private val googleBooksApi: GoogleBooksApiService = RetrofitClient.googleBooksApi,
    private val openLibraryApi: OpenLibraryApiService = RetrofitClient.openLibraryApi
) {

    /**
     * Search books by keyword or title/author query using Retrofit.
     */
    suspend fun searchBooks(query: String): List<OnlineBookResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val cleanQuery = query.trim()

        // 1. Try Google Books API via Retrofit
        try {
            val response = googleBooksApi.searchVolumes(query = cleanQuery, maxResults = 10)
            val items = response.items.orEmpty()
            if (items.isNotEmpty()) {
                return@withContext items.mapNotNull { it.toOnlineBookResult() }
            }
        } catch (e: Exception) {
            // Fall through to Open Library
        }

        // 2. Fallback to Open Library via Retrofit
        try {
            val olResponse = openLibraryApi.searchBooks(query = cleanQuery, limit = 10)
            val docs = olResponse.docs.orEmpty()
            if (docs.isNotEmpty()) {
                return@withContext docs.mapNotNull { it.toOnlineBookResult() }
            }
        } catch (e: Exception) {
            // Error handling
        }

        emptyList()
    }

    /**
     * Fetch book metadata by ISBN using Retrofit from Google Books API
     * with fallback to Open Library API.
     */
    suspend fun searchByIsbn(isbn: String): OnlineBookResult? = withContext(Dispatchers.IO) {
        val cleanIsbn = isbn.replace("-", "").replace(" ", "").trim()
        if (cleanIsbn.isBlank()) return@withContext null

        // 1. Try Google Books API using ISBN query via Retrofit
        try {
            val response = googleBooksApi.searchVolumes(query = "isbn:$cleanIsbn", maxResults = 5)
            val items = response.items.orEmpty()
            val match = items.firstOrNull()?.toOnlineBookResult(fallbackIsbn = cleanIsbn)
            if (match != null) {
                return@withContext match
            }
        } catch (e: Exception) {
            // Fall through to Open Library
        }

        // 2. Try Open Library ISBN endpoint via Retrofit
        try {
            val olBook = openLibraryApi.getBookByIsbn(cleanIsbn)
            val title = olBook.title?.trim()
            if (!title.isNullOrBlank()) {
                val pageCount = olBook.numberOfPages ?: 350
                val coverId = olBook.covers?.firstOrNull() ?: 0L
                val coverUrl = if (coverId > 0) {
                    "https://covers.openlibrary.org/b/id/$coverId-L.jpg"
                } else {
                    "https://covers.openlibrary.org/b/isbn/$cleanIsbn-L.jpg"
                }
                val publisher = olBook.publishers?.firstOrNull() ?: ""
                val pubYear = olBook.publishDate?.takeLast(4)?.filter { it.isDigit() } ?: ""

                return@withContext OnlineBookResult(
                    title = title,
                    author = "Unknown Author",
                    totalPages = pageCount,
                    isbn = cleanIsbn,
                    coverImageUrl = coverUrl,
                    publisher = publisher,
                    publishedYear = pubYear,
                    genre = "General Fiction"
                )
            }
        } catch (e: Exception) {
            // Error handling
        }

        null
    }

    private fun GoogleBookVolumeDto.toOnlineBookResult(fallbackIsbn: String = ""): OnlineBookResult? {
        val info = this.volumeInfo ?: return null
        val title = info.title?.trim() ?: return null
        if (title.isBlank()) return null

        val authors = info.authors?.joinToString(", ") ?: "Unknown Author"
        val pageCount = info.pageCount?.takeIf { it > 0 } ?: 350
        val description = info.description ?: ""
        val publishedDate = info.publishedDate ?: ""
        val publisher = info.publisher ?: ""
        val pubYear = if (publishedDate.length >= 4) publishedDate.substring(0, 4) else ""

        // Extract Genre / Categories
        val categories = info.categories.orEmpty()
        val firstCategory = categories.firstOrNull() ?: ""
        val genre = if (firstCategory.isNotBlank()) {
            firstCategory.split("/").firstOrNull()?.trim() ?: "Fantasy"
        } else {
            "Fantasy"
        }
        val subGenre = if (firstCategory.contains("/")) {
            firstCategory.substringAfter("/").trim()
        } else ""

        // Extract ISBN
        var extractedIsbn = fallbackIsbn
        val identifiers = info.industryIdentifiers.orEmpty()
        for (id in identifiers) {
            val type = id.type ?: ""
            val valStr = id.identifier ?: ""
            if (type == "ISBN_13" && valStr.isNotBlank()) {
                extractedIsbn = valStr
                break
            } else if (type == "ISBN_10" && extractedIsbn.isBlank() && valStr.isNotBlank()) {
                extractedIsbn = valStr
            }
        }

        // Extract Cover Image Link
        val images = info.imageLinks
        var coverUrl = ""
        if (images != null) {
            val candidate = images.extraLarge
                ?: images.large
                ?: images.medium
                ?: images.thumbnail
                ?: images.smallThumbnail
                ?: images.small
                ?: ""

            if (candidate.isNotBlank()) {
                coverUrl = candidate
                    .replace("http://", "https://")
                    .replace("&edge=curl", "")
            }
        }

        if (coverUrl.isBlank() && extractedIsbn.isNotBlank()) {
            coverUrl = "https://covers.openlibrary.org/b/isbn/$extractedIsbn-L.jpg"
        }

        return OnlineBookResult(
            title = title,
            author = authors,
            totalPages = pageCount,
            isbn = extractedIsbn,
            coverImageUrl = coverUrl,
            description = description,
            genre = genre,
            secondaryGenre = subGenre,
            publishedYear = pubYear,
            publisher = publisher
        )
    }

    private fun OpenLibraryDocDto.toOnlineBookResult(): OnlineBookResult? {
        val title = this.title?.trim() ?: return null
        if (title.isBlank()) return null

        val authors = this.authorName?.joinToString(", ") ?: "Unknown Author"
        val pageCount = this.numberOfPagesMedian?.takeIf { it > 0 } ?: 350
        val pubYear = this.firstPublishYear?.toString() ?: ""
        val isbn = this.isbn?.firstOrNull() ?: ""
        val coverId = this.coverI ?: 0L
        val coverUrl = if (coverId > 0) {
            "https://covers.openlibrary.org/b/id/$coverId-L.jpg"
        } else if (isbn.isNotBlank()) {
            "https://covers.openlibrary.org/b/isbn/$isbn-L.jpg"
        } else ""

        val genre = this.subject?.firstOrNull() ?: "Fantasy"

        return OnlineBookResult(
            title = title,
            author = authors,
            totalPages = pageCount,
            isbn = isbn,
            coverImageUrl = coverUrl,
            genre = genre,
            publishedYear = pubYear,
            publisher = this.publisher?.firstOrNull() ?: ""
        )
    }
}
