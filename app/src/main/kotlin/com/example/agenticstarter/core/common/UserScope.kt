package com.example.agenticstarter.core.common

import javax.inject.Qualifier

/**
 * Scope for work done for the signed-in user that must outlive the screen that started it (syncing their data).
 * Its children are cancelled when the user id changes, so no work for one user runs into the next session.
 * Never sign out from a coroutine in this scope: sign-out waits for these children and would wait for itself.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UserScope
