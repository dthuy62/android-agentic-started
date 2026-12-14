package com.example.agenticstarter.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.repository.SettingsRepository
import com.example.agenticstarter.core.model.ThemeMode
import com.example.agenticstarter.data.error.ErrorHandler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
private val THEME_KEY = stringPreferencesKey("theme_mode")

class DataStoreSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val errors: ErrorHandler,
) : SettingsRepository {
    // A corrupt or unreadable file falls back to the default theme; ErrorHandler reports it.
    override val themeMode: Flow<ThemeMode> =
        errors.runCatchingStream(context.settingsDataStore.data)
            .map { result -> result.fold(ifLeft = { ThemeMode.System }, ifRight = { it.themeMode() }) }

    override suspend fun setThemeMode(mode: ThemeMode): Either<DataSourceError, Unit> = errors.runCatching {
        context.settingsDataStore.edit { it[THEME_KEY] = mode.name }
    }.map { }
}

// A stored value from an older version may no longer exist: fall back instead of crashing.
private fun Preferences.themeMode() = ThemeMode.entries.firstOrNull { it.name == this[THEME_KEY] } ?: ThemeMode.System
