package com.example.agenticstarter.core.navigation

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filterIsInstance

/**
 * Hands a result from a screen back to the screen that opened it, like Nav3's result event bus recipe.
 * The opener's ViewModel collects [results] from its init block (it stays alive under the opened screen) and filters
 * by its own request id; the opened screen's ViewModel calls [send] before it closes. The result type lives in the
 * opened feature's `api` module, for example `PaymentResult`.
 *
 * shortcut: results are not saved across process death; the opener must re-check the server (as it should anyway).
 */
@Singleton
class NavigationResults @Inject constructor() {
    private val events = MutableSharedFlow<Any>(extraBufferCapacity = BUFFER)

    fun send(result: Any) {
        events.tryEmit(result)
    }

    inline fun <reified T : Any> results(): Flow<T> = events().filterIsInstance<T>()

    @PublishedApi
    internal fun events(): Flow<Any> = events

    private companion object {
        const val BUFFER = 8
    }
}
