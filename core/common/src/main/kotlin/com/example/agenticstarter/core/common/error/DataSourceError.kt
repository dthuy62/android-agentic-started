package com.example.agenticstarter.core.common.error

/**
 * An expected failure: no connection, too many requests, storage full. Data sources return it as the `Left` of an
 * `Either`; layers above branch on its type and never catch exceptions (ADR 10).
 *
 * Each error family is a sealed type that implements this interface: [CoreError] for failures every feature handles
 * the same way, plus a feature's own family (for example `ChatError`) when a failure means something only there.
 */
interface DataSourceError {
    /** Stable id for logs and support. Never shown as the only message. */
    val code: String

    /** The original exception, for logs only. Never shown to the user. */
    val cause: Throwable?
}

/** Failures every feature handles the same way. Adding one forces every localizer to give it a text. */
sealed class CoreError(override val code: String) : DataSourceError {
    /** Offline, connection refused or timed out. The user can retry. */
    data class NetworkUnavailable(override val cause: Throwable? = null) : CoreError("NETWORK_UNAVAILABLE")

    /** The server refused because of too many requests (HTTP 429). The user waits and retries. */
    data class RateLimited(override val cause: Throwable? = null) : CoreError("RATE_LIMITED")

    /** The device has no space left. */
    data class StorageFull(override val cause: Throwable? = null) : CoreError("STORAGE_FULL")

    /** Anything no mapper recognised: treat it as a bug. The only error that is reported. */
    data class Unexpected(override val cause: Throwable? = null) : CoreError("UNEXPECTED")
}
