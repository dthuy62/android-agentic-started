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
import kotlinx.coroutines.Job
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
 * Every change of session runs under one lock, after the stored session has been restored, so a sign-in waits for a
 * sign-out still clearing. Clearing is not cancellable: leaving the screen that asked for it must not leave half of a
 * user's data behind.
 */
@Singleton
class SessionManagerImpl @Inject constructor(
    private val authGateway: AuthGateway,
    private val sessionStore: SessionStore,
    private val userDataStores: Set<@JvmSuppressWildcards UserDataStore>,
    @param:UserScope private val userScope: CoroutineScope,
    @ApplicationScope appScope: CoroutineScope,
    private val errors: ErrorHandler,
) : SessionManager {
    private val mutex = Mutex()
    private val mutableState = MutableStateFlow<SessionState>(SessionState.Loading)
    override val state: StateFlow<SessionState> = mutableState.asStateFlow()

    // Sign-in and sign-out wait for it: one called before the restore must act on the restored session.
    private val restoration: Job = appScope.launch { restoreSession() }

    private suspend fun restoreSession() = mutex.withLock {
        val session = errors.runCatching(SessionErrorMapper) { sessionStore.readSession() }
            // One that can never be read (Keystore key lost) is removed; a disk error keeps it for the next launch.
            .onLeft { if (it is SessionError.Unreadable) errors.runCatching { sessionStore.clearSession() } }
            .getOrNull()
        mutableState.value = if (session != null && ensureLocalDataBelongsTo(session.userId).isRight()) {
            SessionState.Active(UserId(session.userId))
        } else {
            SessionState.SignedOut()
        }
    }

    override suspend fun signIn(username: String): Either<DataSourceError, Unit> {
        restoration.join()
        return mutex.withLock {
            either {
                val session = errors.runCatching(NetworkErrorMapper) { authGateway.signIn(username) }.bind()
                withContext(NonCancellable) {
                    ensureLocalDataBelongsTo(session.userId).bind()
                    errors.runCatching { sessionStore.saveSession(StoredSession(session.userId, session.accessToken)) }
                        .bind()
                    mutableState.value = SessionState.Active(UserId(session.userId))
                }
            }
        }
    }

    override suspend fun signOut(): Either<DataSourceError, Unit> = endSession(expired = false)

    override suspend fun expire() {
        endSession(expired = true)
    }

    private suspend fun endSession(expired: Boolean): Either<DataSourceError, Unit> = withContext(NonCancellable) {
        restoration.join()
        mutex.withLock {
            if (mutableState.value !is SessionState.Active) return@withLock Unit.right()
            // The session goes first: if it cannot be removed, the next launch would sign the user back in, so a
            // sign-out fails and changes nothing. An expired session is already refused and is ended anyway.
            val sessionCleared = errors.runCatching { sessionStore.clearSession() }
            if (sessionCleared.isLeft() && !expired) return@withLock sessionCleared
            // No screen of the user is shown from here, so none writes their data while it is cleared.
            mutableState.value = SessionState.Ending
            // A failed clear keeps the owner, so the next sign-in of someone else clears again.
            if (clearUserScope().isRight()) errors.runCatching { sessionStore.clearDataOwner() }
            // Emitted even if clearing failed: the app must still leave the signed-in screens.
            mutableState.value = SessionState.SignedOut(expired)
            Unit.right()
        }
    }

    /** Clears the local data unless it already belongs to [userId], then records [userId] as its owner. */
    private suspend fun ensureLocalDataBelongsTo(userId: String): Either<DataSourceError, Unit> = either {
        if (errors.runCatching { sessionStore.readDataOwner() }.bind() == userId) return@either
        clearUserScope().bind()
        errors.runCatching { sessionStore.writeDataOwner(userId) }.bind()
    }

    /** Cancels the work running for the user, then clears every [UserDataStore]. */
    private suspend fun clearUserScope(): Either<DataSourceError, Unit> {
        val userWork = userScope.coroutineContext.job
        userWork.cancelChildren()
        userWork.children.forEach { it.join() }
        // Every store runs even if one fails, so one broken store cannot leave the others' data behind.
        val failures = userDataStores.mapNotNull { errors.runCatching { it.clearUserData() }.leftOrNull() }
        return failures.firstOrNull()?.left() ?: Unit.right()
    }
}
