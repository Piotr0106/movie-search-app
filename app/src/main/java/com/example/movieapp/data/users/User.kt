package com.example.movieapp.data.users

data class User(
    val username: String,
    val email: String,
    val passwordHash: String
)

object UserStore {
    private val users = mutableListOf<User>()

    // Domyślny użytkownik dla testów
    init {
        // Dodaj domyślnego użytkownika przy starcie
        users.add(User("testuser", "test@app.pl", "123"))
    }

    fun findUser(username: String): User? {
        return users.firstOrNull { it.username == username }
    }

    fun register(user: User): Boolean {
        if (findUser(user.username) == null) {
            users.add(user)
            return true
        }
        return false // Użytkownik już istnieje
    }

    fun authenticate(username: String, passwordHash: String): Boolean {
        return users.any {
            it.username == username && it.passwordHash == passwordHash
        }
    }
}

object JwtTokenService {
    // Sekretny klucz (do celów testowych)
    private const val SECRET = "super_tajny_klucz_do_jwt"

    fun generateToken(username: String): String {
        return "JWT_TOKEN:$username:${System.currentTimeMillis()}"
    }

    fun verifyToken(token: String): Boolean {
        if (!token.startsWith("JWT_TOKEN:")) return false

        val parts = token.split(":")
        return parts.size == 3 && parts[0] == "JWT_TOKEN"
    }

    fun getUsernameFromToken(token: String): String? {
        if (verifyToken(token)) {
            return token.split(":")[1]
        }
        return null
    }
}