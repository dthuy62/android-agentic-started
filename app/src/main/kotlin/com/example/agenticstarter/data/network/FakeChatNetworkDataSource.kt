package com.example.agenticstarter.data.network

import com.example.agenticstarter.data.session.SessionStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

/**
 * In-memory backend used when no `backendUrl` is set, so the app runs offline-first with no server. Like a real
 * server it keeps each user's messages apart, telling users apart by the session (a real one reads the token).
 * shortcut: data lives only for the process; set `backendUrl` to sync with a real server.
 */
@Singleton
class FakeChatNetworkDataSource @Inject constructor(private val sessionStore: SessionStore) : ChatNetworkDataSource {
    private val messagesByUser = mutableMapOf<String?, List<NetworkChatMessage>>()

    override suspend fun loadMessages(): List<NetworkChatMessage> {
        delay(LATENCY_MS)
        return messagesByUser[currentUserId()].orEmpty()
    }

    override suspend fun saveMessages(messages: List<NetworkChatMessage>) {
        delay(LATENCY_MS)
        messagesByUser[currentUserId()] = messages
    }

    private suspend fun currentUserId() = sessionStore.readSession()?.userId

    private companion object {
        const val LATENCY_MS = 300L
    }
}
