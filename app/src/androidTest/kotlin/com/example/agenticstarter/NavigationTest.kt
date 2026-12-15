package com.example.agenticstarter

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.example.agenticstarter.feature.chat.impl.R as ChatR
import com.example.agenticstarter.feature.payment.impl.R as PaymentR
import com.example.agenticstarter.feature.settings.impl.R as SettingsR
import com.example.agenticstarter.feature.shop.impl.R as ShopR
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun shop_pays_through_payment_and_gets_the_result_back() {
        composeRule.onNodeWithText(composeRule.string(ShopR.string.shop_title)).performClick()
        composeRule.onNodeWithText(composeRule.string(ShopR.string.shop_buy)).performClick()

        // The fake gateway answers after a short delay; card is preselected and succeeds.
        composeRule.waitUntilExactlyOneExists(
            hasText(composeRule.string(PaymentR.string.payment_method_card)),
            TIMEOUT_MS,
        )
        composeRule.onNode(hasText("Pay ", substring = true) and hasClickAction()).performClick()

        composeRule.waitUntilExactlyOneExists(
            hasTextExactly(composeRule.string(ShopR.string.shop_status_paid)),
            TIMEOUT_MS,
        )
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
