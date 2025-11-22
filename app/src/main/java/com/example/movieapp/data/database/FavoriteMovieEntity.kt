package com.example.movieapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.movieapp.domain.models.MovieItem

@Entity(tableName = "favorite_movies", primaryKeys = ["imdbID", "username"])
data class FavoriteMovieEntity(
    val username: String,
    val imdbID: String,
    val title: String,
    val year: String,
    val type: String,
    val poster: String
)

// Funkcja rozszerzająca do konwersji (z obiektu domenowego na Entity)
fun MovieItem.toEntity(username: String): FavoriteMovieEntity {
    return FavoriteMovieEntity(
        username = username,
        imdbID = this.imdbID,
        title = this.title,
        year = this.year,
        type = this.type,
        poster = this.poster
    )
}

// 🚨 NOWA FUNKCJA ROZSZERZAJĄCA 🚨
fun FavoriteMovieEntity.toDomain(): MovieItem {
    return MovieItem(
        title = this.title,
        year = this.year,
        imdbID = this.imdbID,
        type = this.type,
        poster = this.poster
        // Pamiętaj, że MovieItem nie ma pola 'username', więc go pomijamy.
    )
}