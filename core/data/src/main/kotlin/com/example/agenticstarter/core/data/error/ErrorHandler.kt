package com.example.agenticstarter.core.data.error

import arrow.core.Either
import arrow.core.left
import arrow.core.nonFatalOrThrow
import arrow.core.right
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.common.error.ErrorMapper
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * The one place in the app that catches exceptions (a Konsist test enforces it). Every data source call goes through
 * it, so failures become a [DataSourceError] and layers above never catch. Only [CoreError.Unexpected] is reported.
 * Cancellation and fatal errors such as OutOfMemoryError are rethrown, never turned into a value.
 */
class ErrorHandler @Inject constructor(private val reporter: ErrorReporter) {
    suspend fun <T> runCatching(
        mapper: ErrorMapper<Throwable, DataSourceError> = CoreErrorMapper,
        block: suspend () -> T,
    ): Either<DataSourceError, T> = Either.catch { block() }.mapLeft { toError(it, mapper) }

    /** Every value becomes a `Right`. The first failure becomes one `Left` and the flow ends. */
    fun <T> runCatchingStream(
        flow: Flow<T>,
        mapper: ErrorMapper<Throwable, DataSourceError> = CoreErrorMapper,
    ): Flow<Either<DataSourceError, T>> = flow
        .map<T, Either<DataSourceError, T>> { it.right() }
        .catch { emit(toError(it.nonFatalOrThrow(), mapper).left()) }

    private fun toError(error: Throwable, mapper: ErrorMapper<Throwable, DataSourceError>): DataSourceError =
        mapper.map(error).also { if (it is CoreError.Unexpected) reporter.report(error) }
}
