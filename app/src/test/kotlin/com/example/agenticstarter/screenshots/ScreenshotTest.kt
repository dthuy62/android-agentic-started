package com.example.agenticstarter.screenshots

import androidx.compose.runtime.Composable
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.domain.model.ChatMessage
import com.example.agenticstarter.domain.model.ChatRole
import com.example.agenticstarter.domain.model.ThemeMode
import com.example.agenticstarter.ui.chat.ChatContent
import com.example.agenticstarter.ui.chat.ChatState
import com.example.agenticstarter.ui.login.LoginContent
import com.example.agenticstarter.ui.login.LoginUiState
import com.example.agenticstarter.ui.settings.SettingsContent
import com.example.agenticstarter.ui.settings.SettingsUiState
import com.example.agenticstarter.ui.theme.AppTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshot baselines of the stateless screens, in `app/src/test/screenshots/`.
 * `./gradlew recordRoborazziDebug` rewrites them after an intended UI change; `verifyRoborazziDebug` fails on a diff.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel5)
class ScreenshotTest {
    private val conversation = ChatState(
        messages = persistentListOf(
            ChatMessage(id = 1, role = ChatRole.User, text = "Hello!", createdAtMillis = 0),
            ChatMessage(id = 2, role = ChatRole.Assistant, text = "You said: Hello!", createdAtMillis = 1),
        ),
        input = "How are you?",
    )

    @Test
    fun chat_empty() = snap("chat_empty") { ChatContent(ChatState(), onIntent = {}, onOpenSettings = {}) }

    @Test
    fun chat_conversation() = snap("chat_conversation") {
        ChatContent(conversation, onIntent = {}, onOpenSettings = {})
    }

    @Test
    fun chat_conversation_dark() = snap("chat_conversation_dark", dark = true) {
        ChatContent(conversation, onIntent = {}, onOpenSettings = {})
    }

    @Test
    fun chat_streaming_with_error() = snap("chat_streaming_with_error") {
        ChatContent(conversation.copy(streamingText = "You said", error = CoreError.NetworkUnavailable()), onIntent = {
        }, onOpenSettings = {})
    }

    @Test
    fun chat_unexpected_error_shows_code() = snap("chat_unexpected_error") {
        ChatContent(ChatState(error = CoreError.Unexpected()), onIntent = {}, onOpenSettings = {})
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun chat_conversation_tablet() = snap("chat_conversation_tablet") {
        ChatContent(conversation, onIntent = {}, onOpenSettings = {})
    }

    @Test
    fun settings() = snap("settings") {
        SettingsContent(SettingsUiState(ThemeMode.Dark), onThemeModeSelected = {
        }, onErrorShown = {}, onSignOut = {}, onBack = {})
    }

    @Test
    fun login() = snap("login") { LoginContent(LoginUiState(username = "alice"), onUsernameChange = {}, onSignIn = {}) }

    @Test
    fun login_expired_dark() = snap("login_expired_dark", dark = true) {
        LoginContent(LoginUiState(sessionExpired = true), onUsernameChange = {}, onSignIn = {})
    }

    @Test
    fun login_failed() = snap("login_failed") {
        LoginContent(
            LoginUiState(username = "alice", error = CoreError.NetworkUnavailable()),
            onUsernameChange = {},
            onSignIn = {},
        )
    }

    private fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            AppTheme(darkTheme = dark, dynamicColor = false) { content() }
        }
}
