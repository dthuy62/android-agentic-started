package com.example.agenticstarter.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.domain.repository.SettingsRepository
import com.example.agenticstarter.core.model.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val THEME_KEY = stringPreferencesKey("theme_mode")

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val errors: ErrorHandler,
) : SettingsRepository {
    // A corrupt or unreadable file falls back to the default theme; ErrorHandler reports it.
    override val themeMode: Flow<ThemeMode> =
        errors.runCatchingStream(dataStore.data)
            .map { result -> result.fold(ifLeft = { ThemeMode.System }, ifRight = { it.themeMode() }) }

    override suspend fun setThemeMode(mode: ThemeMode): Either<DataSourceError, Unit> = errors.runCatching {
        dataStore.edit { it[THEME_KEY] = mode.name }
    }.map { }
}

// A stored value from an older version may no longer exist: fall back instead of crashing.
private fun Preferences.themeMode() = ThemeMode.entries.firstOrNull { it.name == this[THEME_KEY] } ?: ThemeMode.System
