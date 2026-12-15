package com.example.agenticstarter.ui.login

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.domain.session.SessionManager
import com.example.agenticstarter.domain.session.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class LoginUiState(
    val username: String = "",
    val signingIn: Boolean = false,
    val error: DataSourceError? = null,
    /** The previous session ended without the user asking: say why they are back here. */
    val sessionExpired: Boolean = false,
) {
    val canSignIn: Boolean get() = username.isNotBlank() && !signingIn
}

/** MVVM-lite. A successful sign-in changes the session, and the app replaces this screen; nothing to do here. */
@HiltViewModel
class LoginViewModel @Inject constructor(private val sessionManager: SessionManager) : ViewModel() {
    private val state = MutableStateFlow(
        LoginUiState(sessionExpired = (sessionManager.state.value as? SessionState.SignedOut)?.expired == true),
    )
    val uiState: StateFlow<LoginUiState> = state.asStateFlow()

    fun onUsernameChange(username: String) {
        state.update { it.copy(username = username, error = null) }
    }

    fun signIn() {
        val current = state.value
        if (!current.canSignIn) return
        state.update { it.copy(signingIn = true, error = null, sessionExpired = false) }
        viewModelScope.launch {
            sessionManager.signIn(current.username.trim()).onLeft { error ->
                state.update { it.copy(signingIn = false, error = error) }
            }
        }
    }
}
