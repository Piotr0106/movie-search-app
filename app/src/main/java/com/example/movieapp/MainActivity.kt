package com.example.movieapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movieapp.ui.theme.MovieAppTheme
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.movieapp.data.models.Movies
import com.example.movieapp.domain.models.MovieItem
import kotlinx.coroutines.delay
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.collections.emptyList
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movieapp.ui.theme.AuthScreen
import com.example.movieapp.ui.theme.FavoritesScreen
import com.example.movieapp.ui.theme.LogsScreen
import com.example.movieapp.ui.theme.MovieDetailsScreen


class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("start aplikacji", "start aplikacji")
        enableEdgeToEdge()
        setContent {
            MovieAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: MovieItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        AsyncImage(
            model = movie.poster,
            contentDescription = "Movie Poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier.aspectRatio(2 / 3f)
        )
    }

}

@Preview(showBackground = true)
@Composable
fun MovieCardPreview() {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        val movie = MovieItem(
            title = "Shrek",
            year = "2001",
            imdbID = "tt0",
            type = "movie",
            poster = "https://m.media-amazon.com/images/M/MV5BN2FkMTRkNTUtYTI0NC00ZjI4LWI5MzUtMDFmOGY0NmU2OGY1XkEyXkFqcGc@._V1_SX300.jpg\""
        )
        AsyncImage(
            model = movie.poster,
            contentDescription = "Movie Poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier.aspectRatio(2 / 3f)
        )
    }
}


@Composable
fun MovieGrid(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onMovieClick: (MovieItem) -> Unit
) {
    val moviesList by viewModel.movies.observeAsState(initial = emptyList<MovieItem>())
    val status by viewModel.status.observeAsState(initial = MainViewModel.Status.Success)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (status) {
            MainViewModel.Status.Loading -> {
                CircularProgressIndicator()
            }
            MainViewModel.Status.Error -> {
                Text("Wystąpił błąd podczas ładowania filmów.")
            }
            MainViewModel.Status.Success -> {
                if (moviesList.isEmpty()) {

                    // 🚨 LOGIKA KOMUNIKATU POCZĄTKOWEGO 🚨
                    if (viewModel.getCurrentQuery().isBlank()) { // Używamy nowej publicznej funkcji
                        Text(
                            text = "Wpisz frazę w wyszukiwarkę, aby wyświetlić filmy/seriale",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(32.dp)
                        )
                    } else {
                        // Brak wyników po nieudanym wyszukiwaniu
                        Text(
                            text = "Nie znaleziono wyników dla frazy: \"${viewModel.getCurrentQuery()}\"",
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Logika wyświetlania siatki
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        // ...
                        content = {
                            items(items = moviesList, key = { it.imdbID }) { movie ->
                                MovieCard(movie = movie, onClick = { onMovieClick(movie) })
                            }
                        }
                    )
                }
            }
        }
    }
}




/*@Composable
fun MovieGrid(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onMovieClick: (MovieItem) -> Unit
) {
    val moviesList by viewModel.movies.observeAsState(initial = emptyList<MovieItem>())
    Log.i("info", moviesList?.size.toString())
    LazyVerticalGrid(
        columns = GridCells.Fixed(4), // 🔹 4 kolumny w rzędzie
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(
            items = moviesList,
            key = { movie -> movie.imdbID }
        ) { movie ->
            MovieCard(
                movie = movie,
                onClick = { onMovieClick(movie) }
            )
        }

    }
}*/



//NAWIGACJA PO APLIKACJI
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: MainViewModel) {

    val isLoggedIn by viewModel.isLoggedIn.observeAsState(initial = false)
    val navController = rememberNavController()

    if (!isLoggedIn) {
        // Jeśli NIE ZALOGOWANY, wyświetl tylko ekran logowania
        AuthScreen(viewModel = viewModel)
    }else{
        NavHost(
            navController = navController,
            startDestination = "grid" // Ekran startowy
        ) {
            // TRASA 1: EKRAN SIATKI (LISTY FILMÓW)
            /*composable(route = "grid") {
                var searchText by remember { mutableStateOf("") }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Filmy (${viewModel.currentUser.value})") },
                            actions = {
                                IconButton(onClick = { navController.navigate("logs") }) {
                                    Icon(Icons.Filled.List, contentDescription = "Logi")
                                }
                                IconButton(onClick = { navController.navigate("favorites") }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Ulubione")
                                }
                                // Przycisk do wylogowania
                                IconButton(onClick = { viewModel.logout() }) {
                                    Icon(Icons.Filled.ExitToApp, contentDescription = "Wyloguj")
                                }
                            }
                        )
                    }

                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        MovieGrid(
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize(),
                            onMovieClick = { movie ->
                                navController.navigate("details/${movie.imdbID}")
                            }
                        )
                    }
                }
            }*/
            //-----------------------------------------------------

            // TRASA 1: EKRAN SIATKI (LISTY FILMÓW)
            composable(route = "grid") {

                // Stany dla pola wyszukiwania
                var searchText by remember { mutableStateOf(viewModel.getCurrentQuery()) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            // Zabezpieczenie przed null w currentUser
                            title = { Text("Filmy (${viewModel.currentUser.value ?: "Gość"})") },
                            actions = {
                                // Przycisk Logi
                                IconButton(onClick = { navController.navigate("logs") }) {
                                    Icon(Icons.Filled.List, contentDescription = "Logi")
                                }
                                // Przycisk Ulubione
                                IconButton(onClick = { navController.navigate("favorites") }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Ulubione")
                                }
                                // Przycisk do wylogowania
                                IconButton(onClick = { viewModel.logout() }) {
                                    Icon(Icons.Filled.ExitToApp, contentDescription = "Wyloguj")
                                }
                            }
                        )
                    }
                ) { paddingValues ->
                    // Używamy Column, aby ułożyć elementy pionowo: Wyszukiwarka nad Siatką
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues) // Padding z TopBar
                    ) {
                        // 🚨 BLOK WYSZUKIWARKI 🚨
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                label = { Text("Wyszukaj film/serial...") },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        // Uruchomienie wyszukiwania po naciśnięciu ENTER
                                        viewModel.searchMovies(searchText)
                                    }
                                ),
                                modifier = Modifier.weight(1f) // Zajmuje większość szerokości
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    // Uruchomienie wyszukiwania po kliknięciu przycisku
                                    viewModel.searchMovies(searchText)
                                },
                                // Upewniamy się, że przycisk ma tę samą wysokość co pole tekstowe
                                modifier = Modifier.height(56.dp)
                            ) {
                                Text("Szukaj")
                            }
                        }

                        // 🚨 SIATKA FILMÓW 🚨
                        MovieGrid(
                            viewModel = viewModel,
                            // fillMaxSize() w Column sprawi, że zajmie resztę dostępnej przestrzeni
                            modifier = Modifier.fillMaxSize(),
                            onMovieClick = { movie ->
                                navController.navigate("details/${movie.imdbID}")
                            }
                        )
                    }
                }
            }






            // TRASA 2 EKRAN ULUBIONYCH
            composable(route = "favorites") {
                FavoritesScreen(
                    viewModel = viewModel,
                    onMovieClick = { movie ->
                        // Przejście do szczegółów filmu z listy ulubionych
                        navController.navigate("details/${movie.imdbID}")
                    },
                    onNavigateHome = {
                        // Powrót do głównej siatki
                        navController.popBackStack("grid", inclusive = false)
                    }
                )
            }

            // TRASA 3: EKRAN SZCZEGÓŁÓW FILMU
            composable(
                route = "details/{imdbId}", // Definiujemy argument w trasie
                arguments = listOf(navArgument("imdbId") { type = NavType.StringType })
            ) { navBackStackEntry ->

                // Pobieramy argument (ID) z trasy
                val imdbId = navBackStackEntry.arguments?.getString("imdbId")

                if (imdbId != null) {
                    MovieDetailsScreen(
                        imdbId = imdbId,
                        viewModel = viewModel,
                        onNavigateBack = {
                            navController.popBackStack() // Funkcja powrotu
                        }
                    )
                }
            }

            // TRASA 4: EKRAN LOGÓW (NOWA)
            composable(route = "logs") {
                LogsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

        }
    }



}