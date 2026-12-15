package com.example.agenticstarter.feature.home.impl

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class HomeContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `tapping a tile opens that mini-app's route`() {
        val opened = mutableListOf<NavKey>()
        composeRule.setContent {
            AppTheme(dynamicColor = false) { HomeContent(testMiniApps, onOpen = { opened += it }) }
        }

        composeRule.onNodeWithText(RuntimeEnvironment.getApplication().getString(android.R.string.cut)).performClick()

        assertEquals(listOf(TestRoute("profile")), opened)
    }
}
