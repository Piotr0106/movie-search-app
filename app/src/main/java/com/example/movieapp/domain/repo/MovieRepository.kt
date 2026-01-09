package com.example.movieapp.domain.repo

import com.example.movieapp.data.database.toEntity
import com.example.movieapp.domain.Result
import com.example.movieapp.domain.models.MovieItem
import com.example.movieapp.domain.models.Movies
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getMovies(query: String, page: Int = 1): Result<Movies>
    suspend fun addFavorite(movie: MovieItem, username: String)
    suspend fun removeFavorite(movie: MovieItem, username: String)
    suspend fun isMovieFavorite(imdbId: String, username: String): Boolean
    fun getFavoriteMovies(username: String): Flow<List<MovieItem>>
    suspend fun getFavoriteMovieById(imdbId: String, username: String): MovieItem?
    suspend fun updateMovieRating(imdbId: String, username: String, rating: Int)
}