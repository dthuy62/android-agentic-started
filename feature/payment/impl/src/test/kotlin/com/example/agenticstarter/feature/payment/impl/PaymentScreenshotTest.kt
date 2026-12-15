package com.example.agenticstarter.feature.payment.impl

import androidx.compose.runtime.Composable
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.designsystem.theme.AppTheme
import com.example.agenticstarter.core.domain.error.PaymentError
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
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
class PaymentScreenshotTest {
    private val checkout = Checkout("o1", 49_000, "VND", listOf(PaymentMethod.Card, PaymentMethod.EWallet))
    private val ready = PaymentUiState(checkout = checkout, selected = PaymentMethod.Card)

    @Test
    fun payment() = snap("payment") { Content(ready) }

    @Test
    fun payment_dark() = snap("payment_dark", dark = true) { Content(ready) }

    @Test
    fun payment_declined() = snap("payment_declined") {
        Content(ready.copy(selected = PaymentMethod.EWallet, error = PaymentError.InsufficientFunds()))
    }

    @Test
    fun payment_load_failed() = snap("payment_load_failed") {
        Content(PaymentUiState(error = CoreError.NetworkUnavailable()))
    }

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun payment_tablet() = snap("payment_tablet") { Content(ready) }

    @Composable
    private fun Content(state: PaymentUiState) =
        PaymentContent(state, onMethodSelected = {}, onPay = {}, onRetry = {}, onCancel = {})

    private fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("src/test/screenshots/$name.png") {
            AppTheme(darkTheme = dark, dynamicColor = false) { content() }
        }
}
