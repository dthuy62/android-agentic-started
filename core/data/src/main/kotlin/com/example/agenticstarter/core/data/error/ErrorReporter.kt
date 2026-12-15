package com.example.agenticstarter.core.data.error

import javax.inject.Inject
import timber.log.Timber

/** Where bugs go. Bind a Crashlytics implementation in `di/RepositoryModule.kt` to send them as non-fatal reports. */
interface ErrorReporter {
    fun report(error: Throwable)
}

class TimberErrorReporter @Inject constructor() : ErrorReporter {
    override fun report(error: Throwable) = Timber.e(error, "Unexpected data source error")
}
