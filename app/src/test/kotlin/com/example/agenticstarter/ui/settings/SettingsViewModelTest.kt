package com.example.agenticstarter.ui.settings

import com.example.agenticstarter.domain.model.ThemeMode
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.domain.session.UserId
import com.example.agenticstarter.testing.FakeSessionManager
import com.example.agenticstarter.testing.FakeSettingsRepository
import com.example.agenticstarter.testing.MainDispatcherRule
import com.example.agenticstarter.testing.storageFull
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
        val vm = SettingsViewModel(FakeSettingsRepository(), FakeSessionManager())
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.onThemeModeSelected(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, vm.uiState.value.themeMode)
    }

    @Test
    fun `a failed save keeps the theme and shows the error once`() = runTest {
        val repository = FakeSettingsRepository().apply { saveError = storageFull }
        val vm = SettingsViewModel(repository, FakeSessionManager())
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.onThemeModeSelected(ThemeMode.Dark)
        assertEquals(ThemeMode.System, vm.uiState.value.themeMode)
        assertEquals(storageFull, vm.uiState.value.error)

        vm.onErrorShown()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `signing out ends the session`() = runTest {
        val sessions = FakeSessionManager(SessionState.Active(UserId("user-a")))
        val vm = SettingsViewModel(FakeSettingsRepository(), sessions)

        vm.signOut()

        assertEquals(SessionState.SignedOut(expired = false), sessions.state.value)
    }

    @Test
    fun `a failed sign-out keeps the user signed in and shows the error`() = runTest {
        val sessions = FakeSessionManager(SessionState.Active(UserId("user-a"))).apply { signOutError = storageFull }
        val vm = SettingsViewModel(FakeSettingsRepository(), sessions)
        backgroundScope.launch(mainRule.dispatcher) { vm.uiState.collect {} }

        vm.signOut()

        assertEquals(SessionState.Active(UserId("user-a")), sessions.state.value)
        assertEquals(storageFull, vm.uiState.value.error)
    }
}
