package com.example.agenticstarter.domain.repository

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.domain.model.ChatMessage
import com.example.agenticstarter.domain.model.ChatRole
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    /** Emits the stored messages; a failure arrives as one `Left`, then the flow ends. */
    fun observeMessages(): Flow<Either<DataSourceError, List<ChatMessage>>>

    suspend fun append(role: ChatRole, text: String): Either<DataSourceError, Unit>

    /** Restores messages from the backend when this device has none yet. Never overwrites local messages. */
    suspend fun refresh(): Either<DataSourceError, Unit>
}
