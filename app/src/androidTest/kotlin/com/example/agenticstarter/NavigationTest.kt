package com.example.agenticstarter

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.agenticstarter.domain.session.SessionManager
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** End to end on a device: real Activity, Hilt graph, Room, the encrypted session store and Navigation 3. */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
class NavigationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var sessions: SessionManager

    private fun string(id: Int) = composeRule.activity.getString(id)

    // The device keeps the session between runs: every test starts signed out.
    @Before
    fun signOut() {
        hiltRule.inject()
        runBlocking { sessions.signOut() }
    }

    @Test
    fun settings_opens_from_chat_and_closes_back_to_it() {
        signIn("alice")

        composeRule.onNodeWithContentDescription(string(R.string.chat_open_settings)).performClick()
        composeRule.onNodeWithText(string(R.string.settings_theme)).assertExists()

        composeRule.onNodeWithContentDescription(string(R.string.settings_back)).performClick()
        composeRule.onNodeWithText(string(R.string.chat_input_hint)).assertExists()
    }

    @Test
    fun the_next_user_does_not_see_the_previous_users_messages() {
        signIn("alice")
        composeRule.onNodeWithText(string(R.string.chat_input_hint)).performTextInput("note from alice")
        composeRule.onNodeWithText(string(R.string.chat_send)).performClick()
        composeRule.waitUntilAtLeastOneExists(hasText("note from alice"), TIMEOUT_MS)

        composeRule.onNodeWithContentDescription(string(R.string.chat_open_settings)).performClick()
        composeRule.onNodeWithText(string(R.string.settings_sign_out)).performClick()

        signIn("bob")
        composeRule.onNodeWithText("note from alice", substring = true).assertDoesNotExist()
    }

    private fun signIn(name: String) {
        composeRule.waitUntilExactlyOneExists(hasText(string(R.string.login_username)), TIMEOUT_MS)
        composeRule.onNodeWithText(string(R.string.login_username)).performTextInput(name)
        composeRule.onNode(hasText(string(R.string.login_sign_in)) and hasClickAction()).performClick()
        composeRule.waitUntilExactlyOneExists(hasText(string(R.string.chat_input_hint)), TIMEOUT_MS)
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
