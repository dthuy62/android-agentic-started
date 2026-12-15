package com.example.agenticstarter.feature.payment.api

import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import kotlinx.serialization.Serializable

/** Pays for an order the server already created. Only the id travels: the amount comes from the server. */
@Serializable
data class PaymentRoute(val orderId: String) : NavKey

/** Opens payment. The caller gets a [PaymentResult] for [orderId] from `NavigationResults`. */
fun Navigator.navigateToPayment(orderId: String) = navigate(PaymentRoute(orderId))

/**
 * What payment hands back to the screen that opened it. A failed attempt is not a result: the user stays on payment
 * to retry or pick another method. Closing with the back gesture sends nothing, which the caller treats as cancelled.
 */
sealed interface PaymentResult {
    val orderId: String

    data class Paid(override val orderId: String, val transactionId: String) : PaymentResult

    data class Cancelled(override val orderId: String) : PaymentResult
}
