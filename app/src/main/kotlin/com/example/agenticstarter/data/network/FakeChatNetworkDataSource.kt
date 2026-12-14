package com.example.agenticstarter.data.network

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

/**
 * In-memory backend used when no `backendUrl` is set, so the app runs offline-first with no server.
 * shortcut: data lives only for the process; set `backendUrl` to sync with a real server.
 */
@Singleton
class FakeChatNetworkDataSource @Inject constructor() : ChatNetworkDataSource {
    private var messages = emptyList<NetworkChatMessage>()

    override suspend fun loadMessages(): List<NetworkChatMessage> {
        delay(LATENCY_MS)
        return messages
    }

    override suspend fun saveMessages(messages: List<NetworkChatMessage>) {
        delay(LATENCY_MS)
        this.messages = messages
    }

    private companion object {
        const val LATENCY_MS = 300L
    }
}
