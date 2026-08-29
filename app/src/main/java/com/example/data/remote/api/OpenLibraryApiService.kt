package com.example.data.remote.api

import com.example.data.remote.model.OpenLibraryIsbnResponseDto
import com.example.data.remote.model.OpenLibrarySearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApiService {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10
    ): OpenLibrarySearchResponseDto

    @GET("isbn/{isbn}.json")
    suspend fun getBookByIsbn(
        @Path("isbn") isbn: String
    ): OpenLibraryIsbnResponseDto
}
