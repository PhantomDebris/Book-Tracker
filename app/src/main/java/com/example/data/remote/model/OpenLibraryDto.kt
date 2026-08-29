package com.example.data.remote.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenLibrarySearchResponseDto(
    @Json(name = "numFound") val numFound: Int? = 0,
    @Json(name = "docs") val docs: List<OpenLibraryDocDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenLibraryDocDto(
    @Json(name = "key") val key: String? = null,
    @Json(name = "title") val title: String? = null,
    @Json(name = "author_name") val authorName: List<String>? = null,
    @Json(name = "first_publish_year") val firstPublishYear: Int? = null,
    @Json(name = "isbn") val isbn: List<String>? = null,
    @Json(name = "number_of_pages_median") val numberOfPagesMedian: Int? = null,
    @Json(name = "cover_i") val coverI: Long? = null,
    @Json(name = "subject") val subject: List<String>? = null,
    @Json(name = "publisher") val publisher: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class OpenLibraryIsbnResponseDto(
    @Json(name = "title") val title: String? = null,
    @Json(name = "number_of_pages") val numberOfPages: Int? = null,
    @Json(name = "publish_date") val publishDate: String? = null,
    @Json(name = "publishers") val publishers: List<String>? = null,
    @Json(name = "isbn_13") val isbn13: List<String>? = null,
    @Json(name = "isbn_10") val isbn10: List<String>? = null,
    @Json(name = "covers") val covers: List<Long>? = null
)
