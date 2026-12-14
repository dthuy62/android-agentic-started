package com.example.agenticstarter.feature.settings.impl

import androidx.compose.runtime.Composable
import com.example.agenticstarter.core.designsystem.theme.AppTheme
import com.example.agenticstarter.core.model.ThemeMode
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshot baselines of the stateless screens, in this module's `src/test/screenshots/`.
 * `./gradlew recordRoborazziDebug` rewrites them after an intended UI change; `verifyRoborazziDebug` fails on a diff.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel5)
class SettingsScreenshotTest {
    @Test
    fun settings() = snap("settings") {
        SettingsContent(SettingsUiState(ThemeMode.Dark), onThemeModeSelected = {}, onErrorShown = {}, onBack = {})
    }

    private fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            AppTheme(darkTheme = dark, dynamicColor = false) { content() }
        }
}
