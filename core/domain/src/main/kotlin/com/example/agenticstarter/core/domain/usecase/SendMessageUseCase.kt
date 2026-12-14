package com.example.agenticstarter.core.domain.usecase

import arrow.core.raise.either
import com.example.agenticstarter.core.common.DispatcherProvider
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.engine.ChatEngine
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.model.ChatRole
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

sealed interface ReplyProgress {
    /** Reply text accumulated so far. */
    data class Streaming(val text: String) : ReplyProgress

    data object Done : ReplyProgress

    data class Failed(val error: DataSourceError) : ReplyProgress
}

/**
 * Real business logic, so it earns a use case: persist the user turn, stream the reply,
 * persist the assistant turn. A pass-through repository call would NOT get one.
 */
class SendMessageUseCase @Inject constructor(
    private val repository: ChatRepository,
    private val engine: ChatEngine,
    private val dispatchers: DispatcherProvider,
) {
    operator fun invoke(text: String): Flow<ReplyProgress> = flow {
        val history = either {
            repository.append(ChatRole.User, text).bind()
            repository.observeMessages().first().bind()
        }.fold(
            ifLeft = {
                emit(ReplyProgress.Failed(it))
                return@flow
            },
            ifRight = { it },
        )

        val reply = StringBuilder()
        var failure: DataSourceError? = null
        // The engine flow ends after its first Left, so collecting to the end sees at most one failure.
        engine.streamReply(history).collect { token ->
            token.fold(
                ifLeft = { failure = it },
                ifRight = { emit(ReplyProgress.Streaming(reply.append(it).toString())) },
            )
        }
        failure?.let {
            emit(ReplyProgress.Failed(it))
            return@flow
        }

        repository.append(ChatRole.Assistant, reply.toString())
            .fold(ifLeft = { emit(ReplyProgress.Failed(it)) }, ifRight = { emit(ReplyProgress.Done) })
    }.flowOn(dispatchers.default)
}
