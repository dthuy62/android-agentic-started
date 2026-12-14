package com.example.agenticstarter.core.domain.engine

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.model.ChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * Port for whatever produces the assistant reply (remote API, Gemini, or an on-device model).
 * Emits text deltas (tokens) as `Right`; a failure arrives as one `Left`, then the flow ends.
 * The use case accumulates the tokens; the engine never touches storage or UI.
 */
interface ChatEngine {
    fun streamReply(history: List<ChatMessage>): Flow<Either<DataSourceError, String>>
}
