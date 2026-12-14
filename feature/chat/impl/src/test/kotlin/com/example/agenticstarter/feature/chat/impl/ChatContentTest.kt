package com.example.agenticstarter.feature.chat.impl

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.designsystem.theme.AppTheme
import com.example.agenticstarter.core.ui.R as CoreUiR
import com.example.agenticstarter.feature.chat.impl.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Rendering logic of the stateless [ChatContent], on the JVM with Robolectric: no device, no Hilt. */
@RunWith(RobolectricTestRunner::class)
class ChatContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<ChatIntent>()
    private var settingsOpened = false

    private fun string(id: Int) = RuntimeEnvironment.getApplication().getString(id)

    private fun show(state: ChatState) = composeRule.setContent {
        AppTheme(dynamicColor = false) {
            ChatContent(state = state, onIntent = { intents += it }, onOpenSettings = { settingsOpened = true })
        }
    }

    @Test
    fun `send is disabled while the input is blank`() {
        show(ChatState(input = "  "))

        composeRule.onNodeWithText(string(R.string.chat_send)).assertIsNotEnabled()
    }

    @Test
    fun `send with text reports SendClicked`() {
        show(ChatState(input = "hello"))

        composeRule.onNodeWithText(string(R.string.chat_send)).assertIsEnabled().performClick()

        assertEquals(listOf(ChatIntent.SendClicked), intents)
    }

    @Test
    fun `settings button calls the navigation callback directly`() {
        show(ChatState())

        composeRule.onNodeWithContentDescription(string(R.string.chat_open_settings)).performClick()

        assertEquals(true, settingsOpened)
        assertEquals(emptyList<ChatIntent>(), intents)
    }

    @Test
    fun `network error shows its message and can be dismissed`() {
        show(ChatState(error = CoreError.NetworkUnavailable()))

        composeRule.onNodeWithText(string(CoreUiR.string.error_network_unavailable)).assertExists()
        composeRule.onNodeWithText(string(R.string.chat_dismiss)).performClick()

        assertEquals(listOf(ChatIntent.ErrorDismissed), intents)
    }
}
