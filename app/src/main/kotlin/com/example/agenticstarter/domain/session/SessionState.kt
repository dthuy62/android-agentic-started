package com.example.agenticstarter.domain.session

/** The backend's id for a user. Local data belongs to one user id at a time. */
@JvmInline
value class UserId(val value: String)

sealed interface SessionState {
    /** The stored session is being read at app start. */
    data object Loading : SessionState

    /** [expired] is true when the session ended without the user asking, so the app can say why. */
    data class SignedOut(val expired: Boolean = false) : SessionState

    data class Active(val userId: UserId) : SessionState
}
