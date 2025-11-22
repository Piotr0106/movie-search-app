package com.example.movieapp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.movieapp.MainViewModel

@Composable
fun AuthScreen(
    viewModel: MainViewModel,
) {
    // Obserwacja stanu zalogowania z ViewModelu
    val isLoggedIn by viewModel.isLoggedIn.observeAsState(initial = false)

    // Jeśli użytkownik jest zalogowany, ten ekran nie jest wyświetlany.
    if (isLoggedIn) {
        // Możemy tu nic nie renderować, bo logikę wyświetlania będzie obsługiwać AppNavigation
        return
    }

    // Wewnętrzne stany dla pól formularza
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) } // Przełącznik Logowanie/Rejestracja
    var message by remember { mutableStateOf("") }

    // Prosty layout centralny
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isRegisterMode) "Rejestracja" else "Logowanie",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // 1. Pole Nazwy Użytkownika
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nazwa użytkownika") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // 2. Pole Hasła
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Hasło") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )

        // 3. Pole Email (Tylko w trybie rejestracji)
        if (isRegisterMode) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (opcjonalnie)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )
        }

        // Komunikat o błędzie/sukcesie
        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = if (message.contains("sukces")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        // Przycisk akcji
        Button(
            onClick = {
                message = ""
                // Walidacja podstawowa
                if (username.isBlank() || password.isBlank()) {
                    message = "Wypełnij pola Nazwa użytkownika i Hasło."
                    return@Button
                }

                val simulatedPasswordHash = password

                if (isRegisterMode) {
                    val success = viewModel.registerUser(username, email, simulatedPasswordHash)
                    if (success) {
                        // Automatyczne logowanie po udanej rejestracji
                        viewModel.login(username, simulatedPasswordHash)
                        message = "Rejestracja zakończona sukcesem i zalogowano!"
                    } else {
                        message = "Błąd: Użytkownik o tej nazwie już istnieje."
                    }
                } else {
                    val success = viewModel.login(username, simulatedPasswordHash)
                    if (success) {
                        message = "Logowanie zakończone sukcesem!"
                        // Ekran zostanie automatycznie ukryty przez logikę w AppNavigation
                    } else {
                        message = "Błąd: Nieprawidłowa nazwa użytkownika lub hasło."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegisterMode) "Zarejestruj się" else "Zaloguj się")
        }

        // Przycisk przełączający tryb
        TextButton(
            onClick = {
                isRegisterMode = !isRegisterMode
                message = "" // Wyczyść wiadomość przy przełączaniu
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                if (isRegisterMode) "Masz już konto? Zaloguj się!"
                else "Nie masz konta? Zarejestruj się!"
            )
        }
    }
}