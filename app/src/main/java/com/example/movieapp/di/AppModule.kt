package com.example.movieapp.di

import androidx.room.Room
import com.example.movieapp.MainViewModel
import com.example.movieapp.data.MovieRepositoryImpl
import com.example.movieapp.data.api.RetrofitClient
import com.example.movieapp.data.database.AppDatabase
import com.example.movieapp.data.database.FavoriteMovieDao
import com.example.movieapp.domain.repo.MovieRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel

val appModule = module {
    single<AppDatabase> {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "movie-database" // Nazwa pliku bazy danych
        ).build()
    }
    single<FavoriteMovieDao> {
        get<AppDatabase>().favoriteMovieDao()
    }
    single { RetrofitClient() }
    single<MovieRepository> { MovieRepositoryImpl(favoriteMovieDao = get()) }
}

val viewModelsModule = module {
    viewModel { MainViewModel() }
}