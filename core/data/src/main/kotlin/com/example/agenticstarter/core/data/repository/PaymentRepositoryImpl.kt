package com.example.agenticstarter.core.data.repository

import arrow.core.Either
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.data.error.PaymentErrorMapper
import com.example.agenticstarter.core.domain.repository.PaymentRepository
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.model.PaymentReceipt
import com.example.agenticstarter.core.network.payment.FakePaymentGateway
import com.example.agenticstarter.core.network.payment.NetworkCheckout
import com.example.agenticstarter.core.network.payment.PaymentGateway
import javax.inject.Inject

class PaymentRepositoryImpl @Inject constructor(
    private val gateway: PaymentGateway,
    private val errors: ErrorHandler,
) : PaymentRepository {
    override suspend fun checkout(orderId: String): Either<DataSourceError, Checkout> =
        errors.runCatching(PaymentErrorMapper) { gateway.checkout(orderId).toModel() }

    override suspend fun pay(orderId: String, method: PaymentMethod): Either<DataSourceError, PaymentReceipt> =
        errors.runCatching(PaymentErrorMapper) { PaymentReceipt(orderId, gateway.pay(orderId, method.wireName)) }
}

// A method this app version does not know is left out rather than shown as something it is not.
private fun NetworkCheckout.toModel() = Checkout(
    orderId,
    amountMinor,
    currency,
    methods.mapNotNull { name ->
        PaymentMethod.entries.find {
            it.wireName ==
                name
        }
    },
)

private val PaymentMethod.wireName
    get() = when (this) {
        PaymentMethod.Card -> FakePaymentGateway.CARD
        PaymentMethod.EWallet -> FakePaymentGateway.EWALLET
    }
