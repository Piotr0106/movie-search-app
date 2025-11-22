package com.example.movieapp.data.logs

import android.util.Log

data class LogEntry(
    val timestamp: Long = System.currentTimeMillis(),
    val user: String,
    val action: String,
    val details: String = ""
)

object LogService {
    private val logs = mutableListOf<LogEntry>()

    // Rejestrowanie działań użytkowników/systemu
    fun logAction(user: String, action: String, details: String = "") {
        val entry = LogEntry(user = user, action = action, details = details)
        logs.add(0, entry) // Dodawanie na początek, żeby najnowsze były pierwsze
        Log.d("LOG_SERVICE", "Zarejestrowano log: $user - $action")
    }

    // Odczyt logów
    fun getLogs(): List<LogEntry> {
        return logs.toList()
    }
}