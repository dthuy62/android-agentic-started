package com.example.agenticstarter.testing

import com.example.agenticstarter.core.common.AppError
import com.example.agenticstarter.core.common.Outcome
import com.example.agenticstarter.domain.engine.ChatEngine
import com.example.agenticstarter.domain.model.ChatMessage
import com.example.agenticstarter.domain.model.ChatRole
import com.example.agenticstarter.domain.model.ThemeMode
import com.example.agenticstarter.domain.repository.ChatRepository
import com.example.agenticstarter.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

// Fakes of domain ports, shared by every feature's tests.
// They beat mocks: real implementations, so tests read like usage.

class FakeChatRepository : ChatRepository {
    private val messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    var failAppend = false
    var refreshError: AppError? = null

    override fun observeMessages(): Flow<List<ChatMessage>> = messages

    override suspend fun append(role: ChatRole, text: String): Outcome<Unit> {
        if (failAppend) return Outcome.Failure(AppError.Storage())
        messages.value += ChatMessage(id = messages.value.size + 1L, role = role, text = text, createdAtMillis = 0L)
        return Outcome.Success(Unit)
    }

    override suspend fun refresh(): Outcome<Unit> = refreshError?.let { Outcome.Failure(it) } ?: Outcome.Success(Unit)
}

class FakeChatEngine(private val tokens: List<String>) : ChatEngine {
    override fun streamReply(history: List<ChatMessage>): Flow<String> = flowOf(*tokens.toTypedArray())
}

class FakeSettingsRepository : SettingsRepository {
    private val mode = MutableStateFlow(ThemeMode.System)
    override val themeMode: Flow<ThemeMode> = mode

    override suspend fun setThemeMode(mode: ThemeMode) {
        this.mode.value = mode
    }
}
