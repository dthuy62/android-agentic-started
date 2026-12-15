package com.example.agenticstarter.data.session

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.right
import com.example.agenticstarter.core.common.ApplicationScope
import com.example.agenticstarter.core.common.UserScope
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.data.error.ErrorHandler
import com.example.agenticstarter.data.error.NetworkErrorMapper
import com.example.agenticstarter.data.network.AuthGateway
import com.example.agenticstarter.domain.session.SessionManager
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.domain.session.UserDataStore
import com.example.agenticstarter.domain.session.UserId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Every change of session runs under one lock, so a sign-in waits for a sign-out still clearing. Clearing is not
 * cancellable: leaving the screen that asked for it must not leave half of a user's data behind.
 */
@Singleton
class SessionManagerImpl @Inject constructor(
    private val gateway: AuthGateway,
    private val store: SessionStore,
    private val userDataStores: Set<@JvmSuppressWildcards UserDataStore>,
    @param:UserScope private val userScope: CoroutineScope,
    @param:ApplicationScope appScope: CoroutineScope,
    private val errors: ErrorHandler,
) : SessionManager {
    private val mutex = Mutex()
    private val mutableState = MutableStateFlow<SessionState>(SessionState.Loading)
    override val state: StateFlow<SessionState> = mutableState.asStateFlow()

    init {
        appScope.launch { restore() }
    }

    private suspend fun restore() = mutex.withLock {
        // An unreadable session (Keystore key lost) is reported by ErrorHandler and reads as signed out.
        val session = errors.runCatching { store.read() }.getOrNull()
        mutableState.value = if (session != null && adoptData(session.userId).isRight()) {
            SessionState.Active(UserId(session.userId))
        } else {
            SessionState.SignedOut()
        }
    }

    override suspend fun signIn(username: String): Either<DataSourceError, Unit> = mutex.withLock {
        either {
            val session = errors.runCatching(NetworkErrorMapper) { gateway.signIn(username) }.bind()
            withContext(NonCancellable) {
                adoptData(session.userId).bind()
                errors.runCatching { store.save(StoredSession(session.userId, session.accessToken)) }.bind()
                mutableState.value = SessionState.Active(UserId(session.userId))
            }
        }
    }

    override suspend fun signOut() = end(expired = false)

    override suspend fun expire() = end(expired = true)

    private suspend fun end(expired: Boolean) = withContext(NonCancellable) {
        mutex.withLock {
            if (mutableState.value !is SessionState.Active) return@withLock
            val cleared = clearUserData().isRight()
            // A failed clear keeps the owner, so the next sign-in of someone else clears again.
            errors.runCatching {
                store.clear()
                if (cleared) store.setDataOwner(null)
            }
            // Emitted even if clearing failed: the app must still leave the signed-in screens.
            mutableState.value = SessionState.SignedOut(expired)
        }
    }

    /** Local data belongs to one user: clear it unless it is already [userId]'s. */
    private suspend fun adoptData(userId: String): Either<DataSourceError, Unit> = either {
        if (errors.runCatching { store.dataOwner() }.bind() == userId) return@either
        clearUserData().bind()
        errors.runCatching { store.setDataOwner(userId) }.bind()
    }

    private suspend fun clearUserData(): Either<DataSourceError, Unit> {
        val job = userScope.coroutineContext.job
        job.cancelChildren()
        job.children.forEach { it.join() }
        // Every store runs even if one fails, so one broken store cannot leave the others' data behind.
        val failures = userDataStores.mapNotNull { errors.runCatching { it.clearUserData() }.leftOrNull() }
        return failures.firstOrNull()?.left() ?: Unit.right()
    }
}
