package com.example.agenticstarter.testing

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.data.error.ErrorReporter
import com.example.agenticstarter.domain.engine.ChatEngine
import com.example.agenticstarter.domain.model.ChatMessage
import com.example.agenticstarter.domain.model.ChatRole
import com.example.agenticstarter.domain.model.ThemeMode
import com.example.agenticstarter.domain.repository.ChatRepository
import com.example.agenticstarter.domain.repository.SettingsRepository
import com.example.agenticstarter.domain.session.SessionManager
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.domain.session.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map

// Fakes of domain ports, shared by every feature's tests.
// They beat mocks: real implementations, so tests read like usage.

class FakeChatRepository : ChatRepository {
    private val messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    var appendError: DataSourceError? = null
    var refreshError: DataSourceError? = null

    override fun observeMessages(): Flow<Either<DataSourceError, List<ChatMessage>>> = messages.map { it.right() }

    override suspend fun append(role: ChatRole, text: String): Either<DataSourceError, Unit> {
        appendError?.let { return it.left() }
        messages.value += ChatMessage(id = messages.value.size + 1L, role = role, text = text, createdAtMillis = 0L)
        return Unit.right()
    }

    override suspend fun refresh(): Either<DataSourceError, Unit> = refreshError?.left() ?: Unit.right()
}

/** Emits [tokens], then [error] as a final `Left` when set, like a real engine wrapped by ErrorHandler. */
class FakeChatEngine(private val tokens: List<String>, private val error: DataSourceError? = null) : ChatEngine {
    override fun streamReply(history: List<ChatMessage>): Flow<Either<DataSourceError, String>> =
        (tokens.map { it.right() } + listOfNotNull(error?.left())).asFlow()
}

class FakeSettingsRepository : SettingsRepository {
    private val mode = MutableStateFlow(ThemeMode.System)
    override val themeMode: Flow<ThemeMode> = mode
    var saveError: DataSourceError? = null

    override suspend fun setThemeMode(mode: ThemeMode): Either<DataSourceError, Unit> {
        saveError?.let { return it.left() }
        this.mode.value = mode
        return Unit.right()
    }
}

/** Signs in instantly as `user-<name>`, like the app's fake gateway, unless [signInError] is set. */
class FakeSessionManager(initial: SessionState = SessionState.SignedOut()) : SessionManager {
    private val mutableState = MutableStateFlow(initial)
    override val state: StateFlow<SessionState> = mutableState
    var signInError: DataSourceError? = null
    var signOutError: DataSourceError? = null
    val signInNames = mutableListOf<String>()

    override suspend fun signIn(username: String): Either<DataSourceError, Unit> {
        signInNames += username
        signInError?.let { return it.left() }
        mutableState.value = SessionState.Active(UserId("user-$username"))
        return Unit.right()
    }

    override suspend fun signOut(): Either<DataSourceError, Unit> {
        signOutError?.let { return it.left() }
        mutableState.value = SessionState.SignedOut(expired = false)
        return Unit.right()
    }

    override suspend fun expire() {
        mutableState.value = SessionState.SignedOut(expired = true)
    }
}

class FakeErrorReporter : ErrorReporter {
    val reported = mutableListOf<Throwable>()

    override fun report(error: Throwable) {
        reported += error
    }
}

val storageFull = CoreError.StorageFull()
