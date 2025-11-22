package com.example.movieapp.ui.theme

// ... odpowiednie importy (Scaffold, TopAppBar, Text, itp.)
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.movieapp.MainViewModel
import com.example.movieapp.MovieCard
import com.example.movieapp.MovieGrid // Użyj istniejącego komponentu

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onMovieClick: (com.example.movieapp.domain.models.MovieItem) -> Unit,
    onNavigateHome: () -> Unit // Dodaj funkcję do nawigacji na ekran główny
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Moje Ulubione Filmy") },
                navigationIcon = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.Home, contentDescription = "Ekran Główny")
                    }
                }
            )
        }
    ) { paddingValues ->
        // Uwaga: Pamiętaj, że MovieGrid w Twoim kodzie używa `viewModel.movies`,
        // ale teraz musimy użyć `viewModel.favoriteMovies`.

        // Możesz zmodyfikować `MovieGrid`, aby przyjmował listę zamiast ViewModelu,
        // lub stworzyć nową wersję specjalnie dla ulubionych.

        // Najprostsza wersja (zakładając, że `MovieGrid` jest elastyczny):
        // Wymaga modyfikacji MovieGrid, aby używał *innej* LiveData (favoriteMovies)
        // Poniższy kod jest uproszczeniem - musisz dostosować MovieGrid.

        // Modyfikacja MovieGrid (tymczasowo dla ulubionych)
        // Wymaga refaktoryzacji MovieGrid lub stworzenia FavoritesGrid
        // Możesz tymczasowo pobrać listę ulubionych tutaj i przekazać:

        // POBRANIE LISTY ULUBIONYCH
        val favoritesList by viewModel.favoriteMovies.observeAsState(initial = emptyList())

        LazyVerticalGrid(
            columns = GridCells.Fixed(4), // 🔹 4 kolumny w rzędzie
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Ważne: użyj paddingValues
                .padding(8.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = favoritesList,
                key = { movie -> movie.imdbID }
            ) { movie ->
                MovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie) }
                )
            }
        }
    }
}