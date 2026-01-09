package com.example.movieapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMovieDao {

    // 1. POBIERANIE WSZYSTKICH: Filtrujemy po nazwie użytkownika
    @Query("SELECT * FROM favorite_movies WHERE username = :username ORDER BY title ASC")
    fun getAllFavorites(username: String): Flow<List<FavoriteMovieEntity>>

    // 2. SPRAWDZANIE CZY ISTNIEJE: Filtrujemy po ID filmu ORAZ nazwie użytkownika
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE imdbID = :imdbId AND username = :username)")
    suspend fun isFavorite(imdbId: String, username: String): Boolean

    // 3. DODAWANIE: Entity już zawiera username, więc wystarczy Insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(movie: FavoriteMovieEntity)

    // 4. USUWANIE: Filtrujemy po ID filmu ORAZ nazwie użytkownika
    @Query("DELETE FROM favorite_movies WHERE imdbID = :imdbId AND username = :username")
    suspend fun deleteFavorite(imdbId: String, username: String)

    @Query("SELECT * FROM favorite_movies WHERE imdbID = :imdbId AND username = :username LIMIT 1")
    suspend fun getFavoriteById(imdbId: String, username: String): FavoriteMovieEntity?

    @Query("UPDATE favorite_movies SET userRating = :rating WHERE imdbID = :imdbId AND username = :username")
    suspend fun updateOnlyRating(imdbId: String, username: String, rating: Int)
}