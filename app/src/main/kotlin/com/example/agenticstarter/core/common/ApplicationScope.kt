package com.example.agenticstarter.core.common

import javax.inject.Qualifier

/**
 * Scope that lives as long as the app, for work that must finish after the screen that started it closes.
 * Not for a user's data: use [UserScope], which a sign-out cancels.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
