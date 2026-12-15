package com.example.agenticstarter.core.data.error

import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.common.error.ErrorMapper
import com.example.agenticstarter.core.domain.error.PaymentError
import com.example.agenticstarter.core.network.payment.PaymentGatewayException

/** Turns the provider's decline codes into [PaymentError]s and passes everything else to [NetworkErrorMapper]. */
object PaymentErrorMapper : ErrorMapper<Throwable, DataSourceError> {
    override fun map(error: Throwable): DataSourceError = when {
        error !is PaymentGatewayException -> NetworkErrorMapper.map(error)
        error.declineCode == "insufficient_funds" -> PaymentError.InsufficientFunds(error)
        // Any other code is still a refusal the user can react to (another method), not a bug.
        else -> PaymentError.Declined(error)
    }
}
