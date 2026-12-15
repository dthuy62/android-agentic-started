package com.example.agenticstarter.data.network

/** A session as the backend returns it. Throws like any data source; ErrorHandler maps it. */
data class NetworkSession(val userId: String, val accessToken: String) {
    // So a token cannot reach a log by accident.
    override fun toString(): String = "NetworkSession(userId=$userId)"
}

interface AuthGateway {
    suspend fun signIn(username: String): NetworkSession
}
