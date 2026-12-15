package com.example.agenticstarter.core.model

enum class PaymentMethod { Card, EWallet }

/** What the server asks the user to pay for an order. The app never computes the amount itself. */
data class Checkout(
    val orderId: String,
    /** In the currency's minor unit (cents for USD; VND has none). */
    val amountMinor: Long,
    /** ISO 4217 code, for example "VND". */
    val currency: String,
    val methods: List<PaymentMethod>,
)

data class PaymentReceipt(val orderId: String, val transactionId: String)
