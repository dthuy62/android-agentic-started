package com.example.agenticstarter.core.common

import javax.inject.Qualifier

/** Scope that lives as long as the app, for work that must finish after the screen that started it closes. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
