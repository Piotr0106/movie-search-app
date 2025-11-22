package com.example.movieapp.data.api

import com.example.movieapp.data.models.Movies
import retrofit2.http.GET
import retrofit2.http.Query

interface MovieApi {
    @GET(".")
    suspend fun getMovies(
        @Query("apikey") apiKey: String = "3efc3eac",
        @Query("s") query: String,
        @Query("page") page: Int = 1
    ): Movies
}