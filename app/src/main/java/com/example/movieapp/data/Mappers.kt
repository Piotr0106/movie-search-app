package com.example.movieapp.data

// aliasy — ułatwiają rozróżnienie modeli domenowych i danych
typealias MoviesDomain = com.example.movieapp.domain.models.Movies
typealias MovieItemDomain = com.example.movieapp.domain.models.MovieItem

typealias MoviesData = com.example.movieapp.data.models.Movies
typealias MovieItemData = com.example.movieapp.data.models.MovieItem

// mapowanie całościowej listy filmów
fun MoviesData.toDomain(): MoviesDomain = MoviesDomain(
    search = search?.map { it.toDomain() } ?: emptyList(),
    totalResults = totalResults,
    response = response
)

// mapowanie pojedynczego filmu
fun MovieItemData.toDomain(): MovieItemDomain = MovieItemDomain(
    title = title,
    year = year,
    imdbID = imdbID,
    type = type,
    poster = poster
)