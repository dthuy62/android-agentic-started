package com.example.agenticstarter.core.data.repository

import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.data.error.FakeErrorReporter
import com.example.agenticstarter.core.domain.error.PaymentError
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.network.payment.NetworkCheckout
import com.example.agenticstarter.core.network.payment.PaymentGateway
import com.example.agenticstarter.core.network.payment.PaymentGatewayException
import java.net.SocketTimeoutException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentRepositoryImplTest {
    private val gateway = FakeGateway()
    private val reporter = FakeErrorReporter()
    private val repository = PaymentRepositoryImpl(gateway, ErrorHandler(reporter))

    @Test
    fun `checkout keeps the methods this app knows and drops the rest`() = runTest {
        gateway.methods = listOf("card", "crypto", "ewallet")

        val checkout = repository.checkout("o1").getOrNull()

        assertEquals(listOf(PaymentMethod.Card, PaymentMethod.EWallet), checkout?.methods)
    }

    @Test
    fun `pay sends the method's wire name and returns the transaction`() = runTest {
        val receipt = repository.pay("o1", PaymentMethod.EWallet).getOrNull()

        assertEquals("ewallet", gateway.paidWith)
        assertEquals("txn-o1", receipt?.transactionId)
    }

    @Test
    fun `decline codes become payment errors and are not reported as bugs`() = runTest {
        gateway.decline = "insufficient_funds"
        assertTrue(repository.pay("o1", PaymentMethod.Card).leftOrNull() is PaymentError.InsufficientFunds)

        gateway.decline = "do_not_honor"
        assertTrue(repository.pay("o1", PaymentMethod.Card).leftOrNull() is PaymentError.Declined)

        assertTrue(reporter.reported.isEmpty())
    }

    @Test
    fun `a timeout is a network error`() = runTest {
        gateway.failure = SocketTimeoutException()

        assertTrue(repository.checkout("o1").leftOrNull() is CoreError.NetworkUnavailable)
    }

    private class FakeGateway : PaymentGateway {
        var methods = listOf("card")
        var decline: String? = null
        var failure: Exception? = null
        var paidWith: String? = null

        override suspend fun checkout(orderId: String): NetworkCheckout {
            failure?.let { throw it }
            return NetworkCheckout(orderId, amountMinor = 1_000, currency = "VND", methods = methods)
        }

        override suspend fun pay(orderId: String, method: String): String {
            decline?.let { throw PaymentGatewayException(it) }
            paidWith = method
            return "txn-$orderId"
        }
    }
}
