package com.example.movieapp.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage

// Importy z Twojego projektu (ViewModel i Modele)
import com.example.movieapp.MainViewModel
import com.example.movieapp.domain.models.MovieItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailsScreen(
    imdbId: String,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {

    var movie by remember { mutableStateOf<MovieItem?>(null) }

    // Sprawdzanie stanu ulubionych
    val isFavorite by viewModel.isFavorite.observeAsState(initial = false)
    var isLoading by remember { mutableStateOf(true) }
    val isLoggedIn by viewModel.isLoggedIn.observeAsState(initial = false)

    LaunchedEffect(key1 = imdbId, key2 = isLoggedIn) {
        // Uruchamiamy ładowanie przy każdej zmianie ID filmu LUB stanu logowania

        // 1. Zaczynamy ładowanie i resetujemy dane
        isLoading = true
        movie = null

        // 2. 🚨 POBRANIE SZCZEGÓŁÓW FILMU 🚨
        // Wywołujemy funkcję, która szuka w aktywnej liście LUB w Ulubionych (Room)
        movie = viewModel.getMovieByImdbId(imdbId)

        // 3. Zarządzanie stanem Ulubionych (Autoryzacja)
        if (isLoggedIn) {
            // Sprawdzamy, czy ten film jest ulubiony dla zalogowanego użytkownika
            viewModel.checkIfFavorite(imdbId)
        } else {
            // Resetujemy ikonę serca dla gości
            viewModel.resetIsFavoriteState()
        }

        // 4. Kończymy ładowanie
        isLoading = false
    }



    /*LaunchedEffect(key1 = imdbId, key2 = isLoggedIn) { // 👈 Obserwujemy oba klucze
        if (isLoggedIn) {
            // Jeśli zalogowany, wywołujemy asynchroniczną weryfikację
            viewModel.checkIfFavorite(imdbId)
        } else {
            // Jeśli wylogowany, stan jest ustawiany na false
            viewModel.resetIsFavoriteState()
        }
    }*/

    /*LaunchedEffect(imdbId) {
        isLoading = true
        // Uruchamiamy nową, asynchroniczną funkcję
        movie = viewModel.getMovieByImdbId(imdbId)
        isLoading = false
    }*/

    //LaunchedEffect(imdbId) {
    //    viewModel.checkIfFavorite(imdbId)
    //}


    Scaffold(
        topBar = {
            // Prosty pasek górny z przyciskiem powrotu
            TopAppBar(
                title = { Text(movie?.title ?: "Szczegóły") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Wróć")
                    }
                }
            )
        }
    ) { paddingValues ->
        // Sprawdzamy, czy film się znalazł
        //if (movie != null) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        else if (movie != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = movie?.poster,
                    contentDescription = "Plakat filmu ${movie?.title}",
                    modifier = Modifier.height(300.dp)
                )

                movie?.title?.let {
                    Text(
                        text = it,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Rok premiery: ${movie?.year}",
                )

                IconButton(onClick = { viewModel.toggleFavorite(movie!!) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Dodaj/Usuń z ulubionych",
                        tint = if (isFavorite) Color.Red else Color.Gray
                    )
                }

            }
        } else {
            // Jeśli coś poszło nie tak i filmu nie znaleziono
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nie znaleziono filmu.")
            }
        }
    }
}