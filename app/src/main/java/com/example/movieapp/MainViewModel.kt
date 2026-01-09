package com.example.movieapp

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.logs.LogService
import com.example.movieapp.data.users.JwtTokenService
import com.example.movieapp.data.users.User
import com.example.movieapp.data.users.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.movieapp.domain.Result
import com.example.movieapp.domain.Error
import com.example.movieapp.domain.models.Movies
import com.example.movieapp.domain.repo.MovieRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import com.example.movieapp.domain.models.MovieItem
import kotlinx.coroutines.flow.flowOf
import kotlin.collections.emptyList

class MainViewModel : ViewModel(), KoinComponent {
    private val movieRepository: MovieRepository by inject()
    val movies = MutableLiveData<List<MovieItem>>(emptyList())
    val result = MutableLiveData<Movies>()
    enum class Status { Loading, Success, Error }
    val status = MutableLiveData(Status.Success)
    private var totalResults = 0
    private var currentQuery: String = ""
    private var currentPage = 1
    val allMovies = mutableListOf<MovieItem>()
    private val existingIds = mutableSetOf<String>()

    // Stan Logowania
    private val _isLoggedIn = MutableLiveData(false)
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    // Aktualnie zalogowany użytkownik
    private val _currentUser = MutableLiveData<String?>(null)
    val currentUser: LiveData<String?> = _currentUser

    private var currentJwtToken: String? = null

    fun getCurrentQuery(): String = currentQuery

    fun searchMovies(query: String) {
        if (query.isNotBlank()) {
            getMovies(query)
        }
    }

    val favoriteMovies: LiveData<List<MovieItem>> = currentUser.switchMap { username ->
        if (username.isNullOrBlank()) {
            flowOf(emptyList<MovieItem>()).asLiveData()
        } else {
            // Używamy username do filtrowania
            movieRepository.getFavoriteMovies(username)
                .asLiveData(viewModelScope.coroutineContext)
        }
    }


    private val _isFavorite = MutableLiveData<Boolean>(false)
    val isFavorite: LiveData<Boolean> = _isFavorite

    fun resetIsFavoriteState() {
        _isFavorite.postValue(false)
    }

    // Rejestracja
    fun registerUser(username: String, email: String, passwordHash: String): Boolean {
        val newUser = User(username, email, passwordHash)
        if (UserStore.register(newUser)) {
            // Po rejestracji logujemy użytkownika
            return login(username, passwordHash)
        }
        return false
    }

    fun login(username: String, passwordHash: String): Boolean {
        if (UserStore.authenticate(username, passwordHash)) {
            // Ustanowienie nowej sesji (token i stan)
            val token = JwtTokenService.generateToken(username)
            currentJwtToken = token

            _currentUser.postValue(username)
            _isLoggedIn.postValue(true)

            LogService.logAction(username, "login")

            return true
        }
        return false
    }

    fun logout() {
        val user = _currentUser.value ?: "Unknown"

        LogService.logAction(user, "logout")

        // Zamknięcie sesji
        currentJwtToken = null
        _currentUser.postValue(null)
        _isLoggedIn.postValue(false)
    }

    fun checkIfFavorite(imdbId: String) {
        resetIsFavoriteState()
        val currentUsername = currentUser.value

        if (currentUsername == null) {
            return
        }

        viewModelScope.launch {
            val isFav = withContext(Dispatchers.IO) {
                movieRepository.isMovieFavorite(imdbId, currentUsername)
            }

            if (isFav) {
                _isFavorite.postValue(true)
            }
        }
    }

    fun toggleFavorite(movie: MovieItem) {
        viewModelScope.launch {
            val currentUsername = currentUser.value
            val token = currentJwtToken // Pobieramy token ze stanu

            //Weryfikacja Autoryzacji
            if (currentUsername == null || token == null || !JwtTokenService.verifyToken(token)) {
                LogService.logAction(
                    "Guest",
                    "Odmowa CRUD",
                    "Brak autoryzacji lub token wygasł."
                )
                _isFavorite.postValue(false)
                return@launch // Przerywamy operację
            }

            val isCurrentlyFav = movieRepository.isMovieFavorite(movie.imdbID, currentUsername)

            if (isCurrentlyFav) {
                movieRepository.removeFavorite(movie, currentUsername)
                LogService.logAction(currentUsername, "Usuń Ulubione (Autoryzowane)", movie.title)
                _isFavorite.postValue(false) // Aktualizacja stanu
            } else {
                movieRepository.addFavorite(movie, currentUsername)
                LogService.logAction(currentUsername, "Dodaj Ulubione (Autoryzowane)", movie.title)
                _isFavorite.postValue(true) // Aktualizacja stanu
            }
        }
    }

    fun getMovies(query: String = currentQuery) {
        // Nie uruchamiaj nowego pobierania, jeśli jedno jest już w toku
        if (status.value == Status.Loading) {
            Log.w("TAG", "getMovies: Zignorowano nowe zapytanie, poprzednie jest w toku.")
            return
        }

        status.postValue(Status.Loading)

        // Resetuj stan dla nowego wyszukiwania
        currentQuery = query
        currentPage = 1
        allMovies.clear()
        totalResults = 0

        // Rozpocznij pobieranie pierwszej strony
        fetchCurrentPage()
    }

    private fun fetchCurrentPage() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                movieRepository.getMovies(query = currentQuery, page = currentPage)
            }

            when (result) {
                is Result.OnSuccess -> {
                    handleSuccess(result.data)
                }
                is Result.OnError -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun handleSuccess(data: Movies) {
        // Sprawdź, czy odpowiedź API nie jest błędem
        if (data.response.toBoolean() && !data.search.isNullOrEmpty()) {

            var addedCount = 0
            data.search.forEach { movie ->
                // Używamy .add() ze zbioru (Set), które zwraca 'true' tylko
                // jeśli element został FAKTYCZNIE dodany (czyli nie był duplikatem)
                if (existingIds.add(movie.imdbID)) {
                    allMovies.add(movie)
                    addedCount++
                }
            }
            totalResults = data.totalResults.toInt()
            Log.i("TAG", " -> Dodano ${data.search.size} filmów. Łącznie: ${allMovies.size}")
        } else if (currentPage == 1) {
            // Jeśli to pierwsza strona i nie ma wyników, zaloguj to wyraźnie
            Log.w("TAG", " -> Nie znaleziono żadnych wyników dla '$currentQuery' (Response: ${data.response})")
        }

        // Zawsze publikuj aktualną listę (nawet jeśli jest pusta)
        movies.postValue(allMovies.toList())
        result.postValue(data) // Zachowanie oryginalnej logiki

        // --- GŁÓWNA LOGIKA PĘTLI ---
        val reachedTargetSize = allMovies.size >= 20
        val hasMoreApiResults = allMovies.size < totalResults && data.response.toBoolean()

        // Sprawdź warunki, aby kontynuować
        if (hasMoreApiResults && !reachedTargetSize) {
            currentPage++
            Log.d("TAG", " -> Kontynuuję, pobieram następną stronę ($currentPage)...")
            fetchCurrentPage()
        } else {
            // Zatrzymujemy się
            Log.i("TAG", " -> Zakończono pobieranie. Osiągnięto limit lub brak wyników.")
            status.postValue(Status.Success)
        }
    }

    private fun handleError(error: Error) {
        Log.i("blad", "blad totalny")
        status.postValue(Status.Error)
    }

    suspend fun getMovieByImdbId(id: String): MovieItem? {
        // 1. Najpierw spróbuj znaleźć film w aktywnej liście (szybki dostęp)
        val activeMovie = allMovies.firstOrNull { it.imdbID == id }
        if (activeMovie != null) return activeMovie

        // 2. Jeśli nie znaleziono w aktywnej liście,
        //    pobierz go z bazy Ulubionych.

        val currentUsername = currentUser.value
        if (currentUsername != null) {
            return withContext(Dispatchers.IO) {
                movieRepository.getFavoriteMovieById(id, currentUsername)
            }
        }

        return null // Film nie istnieje nigdzie (ani w cache, ani w ulubionych)
    }

    fun updateRating(imdbId: String, newRating: Int, movie: MovieItem) {
        val username = currentUser.value ?: return // Pobieramy zalogowanego usera

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                // Wywołujemy repozytorium
                movieRepository.updateMovieRating(imdbId, username, newRating)
                LogService.logAction(username, "Ocena filmu ${movie.title} zmieniona na $newRating!")

                // Opcjonalnie logujemy akcję w Twoim LogService
                Log.i("CRUD", "Zaktualizowano ocenę na $newRating dla filmu $imdbId")
            }
        }
    }

}