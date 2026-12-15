package com.example.agenticstarter.data.session

import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.common.error.ErrorMapper
import com.example.agenticstarter.data.error.CoreErrorMapper
import java.security.GeneralSecurityException

/** Failures of the stored session that the session manager branches on. They never reach the UI. */
sealed class SessionError(override val code: String) : DataSourceError {
    /** The stored session can never be read again (its key is gone, or the bytes are not a session). */
    data class Unreadable(override val cause: Throwable) : SessionError("SESSION_UNREADABLE")
}

/** A decryption or decoding failure is permanent; anything else (a disk error) goes to [CoreErrorMapper]. */
object SessionErrorMapper : ErrorMapper<Throwable, DataSourceError> {
    override fun map(error: Throwable): DataSourceError = when (error) {
        // Tink throws GeneralSecurityException; bad Base64 and kotlinx.serialization throw IllegalArgumentException.
        is GeneralSecurityException, is IllegalArgumentException -> SessionError.Unreadable(error)
        else -> CoreErrorMapper.map(error)
    }
}
