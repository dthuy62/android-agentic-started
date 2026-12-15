package com.example.agenticstarter.data.network

import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.delay

/**
 * Accepts any name: the user id comes from the name, so signing in as the same name is the same user.
 * shortcut: no real backend; replace with a Retrofit or SDK gateway (and a token refresh) with the first auth API.
 */
class FakeAuthGateway @Inject constructor() : AuthGateway {
    override suspend fun signIn(username: String): NetworkSession {
        delay(LATENCY_MS)
        return NetworkSession(userId = "user-${username.trim().lowercase()}", accessToken = "fake-${UUID.randomUUID()}")
    }

    private companion object {
        const val LATENCY_MS = 300L
    }
}
