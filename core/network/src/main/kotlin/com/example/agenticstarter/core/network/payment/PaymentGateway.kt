package com.example.agenticstarter.core.network.payment

/**
 * The payment provider as the app sees it: your backend creates the payment session, the provider's SDK collects the
 * card or wallet, and your backend confirms it. Swap [FakePaymentGateway] for one that does that in
 * `di/NetworkModule.kt`.
 */
interface PaymentGateway {
    suspend fun checkout(orderId: String): NetworkCheckout

    /** Returns the provider's transaction id, or throws [PaymentGatewayException] when the provider refuses. */
    suspend fun pay(orderId: String, method: String): String
}

data class NetworkCheckout(val orderId: String, val amountMinor: Long, val currency: String, val methods: List<String>)

/** A refusal from the provider, with its decline code (for example `insufficient_funds`). */
class PaymentGatewayException(val declineCode: String) : RuntimeException("Payment declined: $declineCode")
