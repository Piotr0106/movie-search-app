package com.example.movieapp.domain.models

data class Movies(
    val search: List<MovieItem>?,
    val totalResults: String,
    val response: String,
)

data class MovieItem(
    val title: String,
    val year: String,
    val imdbID: String,
    val type: String,
    val poster: String,
    val userRating: Int = 0
)