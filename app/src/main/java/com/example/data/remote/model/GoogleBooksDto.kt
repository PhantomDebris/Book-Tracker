package com.example.data.remote.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GoogleBooksResponseDto(
    @Json(name = "totalItems") val totalItems: Int? = 0,
    @Json(name = "items") val items: List<GoogleBookVolumeDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class GoogleBookVolumeDto(
    @Json(name = "id") val id: String? = null,
    @Json(name = "volumeInfo") val volumeInfo: VolumeInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class VolumeInfoDto(
    @Json(name = "title") val title: String? = null,
    @Json(name = "subtitle") val subtitle: String? = null,
    @Json(name = "authors") val authors: List<String>? = null,
    @Json(name = "publisher") val publisher: String? = null,
    @Json(name = "publishedDate") val publishedDate: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "industryIdentifiers") val industryIdentifiers: List<IndustryIdentifierDto>? = null,
    @Json(name = "pageCount") val pageCount: Int? = null,
    @Json(name = "categories") val categories: List<String>? = null,
    @Json(name = "averageRating") val averageRating: Double? = null,
    @Json(name = "ratingsCount") val ratingsCount: Int? = null,
    @Json(name = "imageLinks") val imageLinks: ImageLinksDto? = null,
    @Json(name = "language") val language: String? = null
)

@JsonClass(generateAdapter = true)
data class IndustryIdentifierDto(
    @Json(name = "type") val type: String? = null,
    @Json(name = "identifier") val identifier: String? = null
)

@JsonClass(generateAdapter = true)
data class ImageLinksDto(
    @Json(name = "smallThumbnail") val smallThumbnail: String? = null,
    @Json(name = "thumbnail") val thumbnail: String? = null,
    @Json(name = "small") val small: String? = null,
    @Json(name = "medium") val medium: String? = null,
    @Json(name = "large") val large: String? = null,
    @Json(name = "extraLarge") val extraLarge: String? = null
)
