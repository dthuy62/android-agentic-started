package com.example.agenticstarter.core.domain.usecase

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.model.ChatMessage
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMessagesUseCase @Inject constructor(private val repository: ChatRepository) {
    operator fun invoke(): Flow<Either<DataSourceError, List<ChatMessage>>> = repository.observeMessages()
}
