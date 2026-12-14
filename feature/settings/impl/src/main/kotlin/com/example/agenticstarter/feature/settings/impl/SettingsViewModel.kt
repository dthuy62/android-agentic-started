package com.example.agenticstarter.feature.settings.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.repository.SettingsRepository
import com.example.agenticstarter.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.System,
    /** A failed save, shown once; the screen calls [SettingsViewModel.onErrorShown] after showing it (ADR 8). */
    val error: DataSourceError? = null,
)

/**
 * MVVM-lite: one UiState exposed as StateFlow, user actions are plain functions.
 * No intent classes and no effects, because this screen has neither complex state nor one-shot events.
 * It talks to the repository directly: a use case here would be a pass-through.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: SettingsRepository) : ViewModel() {
    private val error = MutableStateFlow<DataSourceError?>(null)

    val uiState: StateFlow<SettingsUiState> =
        combine(repository.themeMode, error) { mode, error -> SettingsUiState(themeMode = mode, error = error) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SettingsUiState())

    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode).onLeft { error.value = it } }
    }

    fun onErrorShown() {
        error.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
