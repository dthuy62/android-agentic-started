package com.example.agenticstarter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agenticstarter.domain.model.ThemeMode
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.navigation.AppNavigation
import com.example.agenticstarter.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val dark =
                when (themeMode) {
                    ThemeMode.System -> isSystemInDarkTheme()
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                }
            val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
            AppTheme(darkTheme = dark) {
                when (val session = sessionState) {
                    // Reading the stored session takes a moment at start; show nothing rather than the wrong screen.
                    // Ending: the user's data is being cleared; show nothing of theirs meanwhile.
                    SessionState.Loading, SessionState.Ending -> Unit
                    // A new key per user: the old navigation leaves composition and every screen's ViewModel is
                    // cleared, so nothing shown for one user survives into the next session.
                    is SessionState.Active -> key(session.userId) { AppNavigation(signedIn = true) }
                    is SessionState.SignedOut -> key(null) { AppNavigation(signedIn = false) }
                }
            }
        }
    }
}
