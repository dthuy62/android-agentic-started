package com.example.agenticstarter.core.domain.error

import com.example.agenticstarter.core.common.error.DataSourceError

/** Failures that only mean something for a payment. Offline or unexpected failures stay `CoreError`s. */
sealed class PaymentError(override val code: String) : DataSourceError {
    /** The provider refused the payment. The user can try another method. */
    data class Declined(override val cause: Throwable? = null) : PaymentError("PAYMENT_DECLINED")

    /** Not enough money in the chosen account or wallet. */
    data class InsufficientFunds(override val cause: Throwable? = null) : PaymentError("PAYMENT_INSUFFICIENT_FUNDS")
}
