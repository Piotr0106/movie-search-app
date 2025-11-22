package com.example.movieapp.domain.repo

import com.example.movieapp.domain.Result
import com.example.movieapp.domain.models.MovieItem
import com.example.movieapp.domain.models.Movies
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getMovies(query: String, page: Int = 1): Result<Movies>
    suspend fun addFavorite(movie: MovieItem, username: String) // 👈 Zmiana
    suspend fun removeFavorite(movie: MovieItem, username: String) // 👈 Zmiana
    suspend fun isMovieFavorite(imdbId: String, username: String): Boolean // 👈 Zmiana
    fun getFavoriteMovies(username: String): Flow<List<MovieItem>> // 👈 Zmiana
    // NOWA METODA: Pobiera pojedynczy ulubiony film po ID
    suspend fun getFavoriteMovieById(imdbId: String, username: String): MovieItem?
}