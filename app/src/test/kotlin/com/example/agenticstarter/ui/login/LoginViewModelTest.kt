package com.example.agenticstarter.ui.login

import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.domain.session.UserId
import com.example.agenticstarter.testing.FakeSessionManager
import com.example.agenticstarter.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val sessions = FakeSessionManager()

    @Test
    fun `signing in with a name starts the session with the trimmed name`() {
        val vm = LoginViewModel(sessions)

        vm.onUsernameChange("  alice ")
        vm.signIn()

        assertEquals(listOf("alice"), sessions.signInNames)
        assertEquals(SessionState.Active(UserId("user-alice")), sessions.state.value)
    }

    @Test
    fun `a blank name does not sign in`() {
        val vm = LoginViewModel(sessions)

        vm.onUsernameChange("   ")
        vm.signIn()

        assertTrue(sessions.signInNames.isEmpty())
        assertFalse(vm.uiState.value.canSignIn)
    }

    @Test
    fun `a failed sign-in shows the error and lets the user try again`() {
        sessions.signInError = CoreError.NetworkUnavailable()
        val vm = LoginViewModel(sessions)

        vm.onUsernameChange("alice")
        vm.signIn()

        assertEquals(CoreError.NetworkUnavailable(), vm.uiState.value.error)
        assertTrue(vm.uiState.value.canSignIn)
    }

    @Test
    fun `says the session expired when it did`() {
        val vm = LoginViewModel(FakeSessionManager(SessionState.SignedOut(expired = true)))

        assertTrue(vm.uiState.value.sessionExpired)
    }
}
