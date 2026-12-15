package com.example.agenticstarter.domain.session

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import kotlinx.coroutines.flow.StateFlow

/**
 * The signed-in lifecycle, and the only way to change it. Local user data belongs to one [UserId]: whenever the
 * user id changes (sign-out, or a sign-in as someone else) every [UserDataStore] is cleared and work in the user
 * scope is cancelled before the new state is emitted. Signing in again as the same user keeps their data.
 */
interface SessionManager {
    val state: StateFlow<SessionState>

    suspend fun signIn(username: String): Either<DataSourceError, Unit>

    /**
     * The user asked to sign out. Fails, and the user stays signed in, only when the stored session cannot be
     * removed: reporting a sign-out that the next launch would undo would be worse.
     */
    suspend fun signOut(): Either<DataSourceError, Unit>

    /**
     * The session ended without the user asking, such as a refused token refresh. Always signs out: the token is
     * already refused, so a copy left behind by a failed write only expires again at the next launch.
     */
    suspend fun expire()
}
