package com.example.agenticstarter

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.example.agenticstarter.feature.chat.impl.R as ChatR
import com.example.agenticstarter.feature.settings.impl.R as SettingsR
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test

/** End to end on a device: Home tiles from Hilt, Room and Navigation 3 across three feature modules. */
@HiltAndroidTest
class NavigationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.string(id: Int) =
        activity.getString(id)

    @Test
    fun home_opens_chat_and_chat_opens_settings() {
        composeRule.onNodeWithText(composeRule.string(ChatR.string.chat_title)).performClick()
        composeRule.onNodeWithContentDescription(composeRule.string(ChatR.string.chat_open_settings)).performClick()
        composeRule.onNodeWithText(composeRule.string(SettingsR.string.settings_theme)).assertExists()

        composeRule.onNodeWithContentDescription(composeRule.string(SettingsR.string.settings_back)).performClick()
        composeRule.onNodeWithText(composeRule.string(ChatR.string.chat_input_hint)).assertExists()
    }
}
