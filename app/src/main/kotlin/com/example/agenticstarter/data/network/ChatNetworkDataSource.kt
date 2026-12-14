package com.example.agenticstarter.data.network

import kotlinx.serialization.Serializable

/** Wire shape of a message. Kept apart from the Room entity and the domain model so each can change on its own. */
@Serializable
data class NetworkChatMessage(val role: String, val text: String, val createdAtMillis: Long)

/** The backend as the data layer sees it. Implementations throw on failure; the repository turns that into Outcome. */
interface ChatNetworkDataSource {
    suspend fun loadMessages(): List<NetworkChatMessage>

    suspend fun saveMessages(messages: List<NetworkChatMessage>)
}
