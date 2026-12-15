package com.example.agenticstarter.feature.home.impl

import androidx.compose.runtime.Composable
import com.example.agenticstarter.core.designsystem.theme.AppTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Screenshot baselines in this module's `src/test/screenshots/`; see `.claude/rules/testing.md`. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel5)
class HomeScreenshotTest {
    @Test
    fun home() = snap("home") { HomeContent(testMiniApps, onOpen = {}) }

    @Test
    fun home_dark() = snap("home_dark", dark = true) { HomeContent(testMiniApps, onOpen = {}) }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun home_tablet() = snap("home_tablet") { HomeContent(testMiniApps, onOpen = {}) }

    private fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            AppTheme(darkTheme = dark, dynamicColor = false) { content() }
        }
}
