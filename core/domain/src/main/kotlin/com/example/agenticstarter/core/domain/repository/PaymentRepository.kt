package com.example.agenticstarter.core.domain.repository

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.model.PaymentReceipt

/** Pays for an order the server already created. Card details never pass through the app. */
interface PaymentRepository {
    suspend fun checkout(orderId: String): Either<DataSourceError, Checkout>

    /** A `Left` of `PaymentError` means the provider refused; anything else is a `CoreError`. */
    suspend fun pay(orderId: String, method: PaymentMethod): Either<DataSourceError, PaymentReceipt>
}
