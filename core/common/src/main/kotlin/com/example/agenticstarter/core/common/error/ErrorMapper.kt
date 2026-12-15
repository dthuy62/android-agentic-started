package com.example.agenticstarter.core.common.error

/**
 * Translates an error from one form to another: a library exception to a [DataSourceError] in `data/`, or a
 * [DataSourceError] to a string resource in `ui/`. A feature mapper handles its own cases and passes the rest on.
 */
fun interface ErrorMapper<in From, out To> {
    fun map(error: From): To
}
