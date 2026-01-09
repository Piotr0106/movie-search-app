package com.example.movieapp.data

import com.example.movieapp.data.api.RetrofitClient
import com.example.movieapp.data.database.FavoriteMovieDao
import com.example.movieapp.data.database.toDomain
import com.example.movieapp.data.database.toEntity
import com.example.movieapp.domain.models.Movies
import com.example.movieapp.domain.repo.MovieRepository
import com.example.movieapp.domain.Result
import com.example.movieapp.domain.models.MovieItem
import com.example.movieapp.domain.toError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MovieRepositoryImpl (private val favoriteMovieDao: FavoriteMovieDao) : MovieRepository, KoinComponent {
    private val retrofitClient: RetrofitClient by  inject()
    private val api = retrofitClient.api

    override suspend fun getMovies(query: String, page: Int): Result<Movies> {
        val result = api.getMovies(
            query = query,
            page = page
        )
        return Result.withValue(result.toDomain())
    }

    override suspend fun addFavorite(movie: MovieItem, username: String) {
        favoriteMovieDao.insertFavorite(movie.toEntity(username))
    }

    override suspend fun removeFavorite(movie: MovieItem, username: String) {
        favoriteMovieDao.deleteFavorite(movie.imdbID, username)
    }

    override fun getFavoriteMovies(username: String): Flow<List<MovieItem>> {
        return favoriteMovieDao.getAllFavorites(username).map { entities ->
            entities.map { entity ->
                MovieItem(
                    title = entity.title,
                    year = entity.year,
                    imdbID = entity.imdbID,
                    type = entity.type,
                    poster = entity.poster,
                    userRating = entity.userRating
                )
            }
        }
    }

    override suspend fun isMovieFavorite(imdbId: String, username: String): Boolean {
        return favoriteMovieDao.isFavorite(imdbId, username)
    }

    override suspend fun getFavoriteMovieById(imdbId: String, username: String): MovieItem? {
        val entity = favoriteMovieDao.getFavoriteById(imdbId, username)
        return entity?.toDomain()
    }

    override suspend fun updateMovieRating(
        imdbId: String,
        username: String,
        rating: Int
    ) {
        favoriteMovieDao.updateOnlyRating(imdbId, username, rating)
    }

    private fun <T> Throwable.toResultError(): Result<T> {
        val error = this.toError()
        return Result.withError(error)
    }
}