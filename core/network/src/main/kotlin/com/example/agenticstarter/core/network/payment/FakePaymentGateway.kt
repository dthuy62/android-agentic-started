package com.example.agenticstarter.core.network.payment

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

/**
 * Stands in for the backend and the provider SDK. Every order costs [PRICE_VND]; card payments succeed and e-wallet
 * payments are refused for insufficient funds, so both paths can be tried in the app.
 */
@Singleton
class FakePaymentGateway @Inject constructor() : PaymentGateway {
    override suspend fun checkout(orderId: String): NetworkCheckout {
        delay(LATENCY_MS)
        return NetworkCheckout(orderId, amountMinor = PRICE_VND, currency = "VND", methods = listOf(CARD, EWALLET))
    }

    override suspend fun pay(orderId: String, method: String): String {
        delay(LATENCY_MS)
        if (method == EWALLET) throw PaymentGatewayException("insufficient_funds")
        return "txn-$orderId"
    }

    companion object {
        const val CARD = "card"
        const val EWALLET = "ewallet"
        const val PRICE_VND = 49_000L
        private const val LATENCY_MS = 500L
    }
}
