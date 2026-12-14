package com.example.agenticstarter.core.ui.error

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.ui.R

/**
 * The only place that holds the text for [CoreError]s. A feature with its own error family handles it first and
 * passes the rest here, for example `if (error is ChatError) ... else error.message()`.
 * The `when` has no `else`, so a new [CoreError] without a text does not compile.
 */
@Composable
fun DataSourceError.message(): String = when (this) {
    is CoreError -> when (this) {
        is CoreError.NetworkUnavailable -> stringResource(R.string.error_network_unavailable)
        is CoreError.RateLimited -> stringResource(R.string.error_rate_limited)
        is CoreError.StorageFull -> stringResource(R.string.error_storage_full)
        is CoreError.Unexpected -> stringResource(R.string.error_unexpected, code)
    }
    // A feature error that reached here has no text of its own: show its code so support can find it.
    else -> stringResource(R.string.error_unexpected, code)
}
