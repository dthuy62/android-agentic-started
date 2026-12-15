package com.example.agenticstarter.feature.shop.impl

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
class ShopScreenshotTest {
    @Test
    fun shop() = snap("shop") { ShopContent(ShopUiState(), onBuy = {}, onBack = {}) }

    @Test
    fun shop_paid_dark() = snap("shop_paid_dark", dark = true) {
        ShopContent(ShopUiState(orderId = "o1", status = OrderStatus.Paid), onBuy = {}, onBack = {})
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun shop_tablet() = snap("shop_tablet") { ShopContent(ShopUiState(), onBuy = {}, onBack = {}) }

    private fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            AppTheme(darkTheme = dark, dynamicColor = false) { content() }
        }
}
