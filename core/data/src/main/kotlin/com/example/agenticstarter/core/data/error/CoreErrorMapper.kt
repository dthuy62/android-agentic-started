package com.example.agenticstarter.core.data.error

import android.database.sqlite.SQLiteFullException
import android.system.ErrnoException
import android.system.OsConstants
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.common.error.ErrorMapper
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketException
import java.net.UnknownHostException
import retrofit2.HttpException

/**
 * Maps library exceptions that mean the same thing in every feature. Feature mappers handle their own cases first and
 * pass the rest here. HTTP codes such as 401 or 404 are not mapped here: only the feature knows what they mean for its
 * request. Too many requests (429) means the same everywhere, so it is.
 */
object CoreErrorMapper : ErrorMapper<Throwable, DataSourceError> {
    private const val HTTP_TOO_MANY_REQUESTS = 429

    override fun map(error: Throwable): DataSourceError = when (error) {
        is DataSourceException -> error.error
        is HttpException if error.code() == HTTP_TOO_MANY_REQUESTS -> CoreError.RateLimited(error)
        is SQLiteFullException -> CoreError.StorageFull(error)
        is IOException if error.isNoSpaceLeft() -> CoreError.StorageFull(error)
        // DNS failure, refused or reset connection, timeout. Other IOExceptions may be disk errors, so they stay
        // unexpected here; NetworkErrorMapper treats every IOException of a network call as a connection problem.
        is UnknownHostException, is SocketException, is InterruptedIOException -> CoreError.NetworkUnavailable(error)
        else -> CoreError.Unexpected(error)
    }

    private fun IOException.isNoSpaceLeft() = (cause as? ErrnoException)?.errno == OsConstants.ENOSPC
}

/** For calls that only touch the network: there, any [IOException] means the connection failed. */
object NetworkErrorMapper : ErrorMapper<Throwable, DataSourceError> {
    override fun map(error: Throwable): DataSourceError = when (val core = CoreErrorMapper.map(error)) {
        is CoreError.Unexpected if error is IOException -> CoreError.NetworkUnavailable(error)
        else -> core
    }
}
