package com.example.data.remote.api

import com.example.data.remote.model.GoogleBookVolumeDto
import com.example.data.remote.model.GoogleBooksResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GoogleBooksApiService {

    @GET("books/v1/volumes")
    suspend fun searchVolumes(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 10,
        @Query("printType") printType: String = "books"
    ): GoogleBooksResponseDto

    @GET("books/v1/volumes/{volumeId}")
    suspend fun getVolumeById(
        @Path("volumeId") volumeId: String
    ): GoogleBookVolumeDto
}
