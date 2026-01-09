package com.example.movieapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.movieapp.MainViewModel
import com.example.movieapp.domain.models.MovieItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailsScreen(
    imdbId: String,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    // OBSERWACJA STANU (R - Read)
    val isFavorite by viewModel.isFavorite.observeAsState(false)
    val favoriteMovies by viewModel.favoriteMovies.observeAsState(emptyList())

    // Znalezienie filmu w bazie lokalnej, aby pobrać zapisaną ocenę (Update context)
    val favoriteMovieInDb = favoriteMovies.find { it.imdbID == imdbId }

    // Dane filmu z API lub cache
    var movie by remember { mutableStateOf<MovieItem?>(null) }

    // Pobranie danych przy wejściu na ekran
    LaunchedEffect(imdbId) {
        viewModel.checkIfFavorite(imdbId)
        movie = viewModel.getMovieByImdbId(imdbId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Szczegóły") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz")
                    }
                },
                actions = {
                    // PRZYCISK ULUBIONE (C/D - Create/Delete)
                    IconButton(onClick = {
                        movie?.let { viewModel.toggleFavorite(it) }
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Ulubione",
                            tint = if (isFavorite) Color.Red else Color.Gray
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // PLAKAT
            AsyncImage(
                model = movie?.poster,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(350.dp)
                    .width(240.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // TYTUŁ I ROK
            Text(
                text = movie?.title ?: "Ładowanie...",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Rok wydania: ${movie?.year}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )

            // SEKCJA OCENY (U - Update)
            if (isFavorite) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                Text(
                    text = "TWOJA OCENA",
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Wyświetlamy ocenę z bazy danych
                MovieRatingBar(
                    currentRating = favoriteMovieInDb?.userRating ?: 0,
                    onRatingChanged = { newRating ->
                        // WYWOŁANIE AKTUALIZACJI W CRUD
                        viewModel.updateRating(imdbId, newRating, movie!!)
                    }
                )

                if ((favoriteMovieInDb?.userRating ?: 0) > 0) {
                    Text(
                        text = "${favoriteMovieInDb?.userRating}/10",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // OPIS (Miejsce na dodatkowe dane z API)
            Text(
                text = "Typ: ${movie?.type?.uppercase()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun MovieRatingBar(
    currentRating: Int,
    onRatingChanged: (Int) -> Unit
) {
    // 5 gwiazdek zmieści się w jednym rzędzie (Row)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        (1..5).forEach { index ->
            IconButton(
                onClick = { onRatingChanged(index) },
                modifier = Modifier.size(56.dp) // Nieco większe przyciski dla wygody
            ) {
                Icon(
                    imageVector = if (index <= currentRating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Ocena $index",
                    tint = if (index <= currentRating) Color(0xFFFFD700) else Color.LightGray,
                    modifier = Modifier.size(42.dp)
                )
            }
        }
    }
}