package com.example.agenticstarter.core.data.engine

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.domain.engine.ChatEngine
import com.example.agenticstarter.core.model.ChatMessage
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Placeholder engine so the app runs end to end with no backend or model.
 * Replace by binding another [ChatEngine] in RepositoryModule: Gemini via Firebase AI Logic,
 * an on-device model (MediaPipe / llama.cpp), or your own API. No other file changes.
 */
class EchoChatEngine @Inject constructor(private val errors: ErrorHandler) : ChatEngine {
    override fun streamReply(history: List<ChatMessage>): Flow<Either<DataSourceError, String>> =
        errors.runCatchingStream(
            tokens(history),
        )

    private fun tokens(history: List<ChatMessage>): Flow<String> = flow {
        val last = history.lastOrNull()?.text.orEmpty()
        "You said: $last".split(" ").forEachIndexed { index, word ->
            delay(TOKEN_DELAY_MS)
            emit(if (index == 0) word else " $word")
        }
    }

    private companion object {
        const val TOKEN_DELAY_MS = 60L
    }
}
