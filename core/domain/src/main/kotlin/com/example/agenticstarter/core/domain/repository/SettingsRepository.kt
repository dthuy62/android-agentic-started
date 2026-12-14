package com.example.agenticstarter.core.domain.repository

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** The stored theme. A read failure falls back to [ThemeMode.System]: never worth an error screen. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode): Either<DataSourceError, Unit>
}
