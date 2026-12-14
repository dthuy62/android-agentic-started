package com.example.agenticstarter.feature.settings.impl

import com.example.agenticstarter.core.model.ThemeMode
import com.example.agenticstarter.core.testing.FakeSettingsRepository
import com.example.agenticstarter.core.testing.MainDispatcherRule
import com.example.agenticstarter.core.testing.storageFull
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `selecting a theme updates ui state`() = runTest {
        val vm = SettingsViewModel(FakeSettingsRepository())
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.onThemeModeSelected(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, vm.uiState.value.themeMode)
    }

    @Test
    fun `a failed save keeps the theme and shows the error once`() = runTest {
        val repository = FakeSettingsRepository().apply { saveError = storageFull }
        val vm = SettingsViewModel(repository)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.onThemeModeSelected(ThemeMode.Dark)
        assertEquals(ThemeMode.System, vm.uiState.value.themeMode)
        assertEquals(storageFull, vm.uiState.value.error)

        vm.onErrorShown()
        assertNull(vm.uiState.value.error)
    }
}
