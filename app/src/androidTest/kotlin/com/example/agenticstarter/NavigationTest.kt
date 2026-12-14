package com.example.agenticstarter

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test

/** End to end on a device: real Activity, Hilt graph, Room and Navigation 3. */
@HiltAndroidTest
class NavigationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.string(id: Int) =
        activity.getString(id)

    @Test
    fun settings_opens_from_chat_and_closes_back_to_it() {
        composeRule.onNodeWithContentDescription(composeRule.string(R.string.chat_open_settings)).performClick()
        composeRule.onNodeWithText(composeRule.string(R.string.settings_theme)).assertExists()

        composeRule.onNodeWithContentDescription(composeRule.string(R.string.settings_back)).performClick()
        composeRule.onNodeWithText(composeRule.string(R.string.chat_input_hint)).assertExists()
    }
}
