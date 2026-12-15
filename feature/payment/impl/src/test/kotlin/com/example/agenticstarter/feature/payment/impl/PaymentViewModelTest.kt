package com.example.agenticstarter.feature.payment.impl

import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.domain.error.PaymentError
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.navigation.NavigationResults
import com.example.agenticstarter.core.testing.FakePaymentRepository
import com.example.agenticstarter.core.testing.MainDispatcherRule
import com.example.agenticstarter.feature.payment.api.PaymentResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PaymentViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakePaymentRepository()
    private val results = NavigationResults()

    private fun TestScope.sentResults() = mutableListOf<PaymentResult>().also { list ->
        backgroundScope.launch(mainRule.dispatcher) { results.results<PaymentResult>().toList(list) }
    }

    @Test
    fun `loads the amount from the server and preselects the first method`() = runTest {
        val vm = PaymentViewModel("o1", repository, results)

        assertEquals(49_000L, vm.uiState.value.checkout?.amountMinor)
        assertEquals(PaymentMethod.Card, vm.uiState.value.selected)
    }

    @Test
    fun `a failed load shows the error and retry loads again`() = runTest {
        repository.checkoutError = CoreError.NetworkUnavailable()
        val vm = PaymentViewModel("o1", repository, results)
        assertTrue(vm.uiState.value.error is CoreError.NetworkUnavailable)

        repository.checkoutError = null
        vm.load()

        assertNull(vm.uiState.value.error)
        assertEquals("o1", vm.uiState.value.checkout?.orderId)
    }

    @Test
    fun `paying sends Paid to the opener and closes`() = runTest {
        val sent = sentResults()
        val vm = PaymentViewModel("o1", repository, results)

        vm.pay()

        assertEquals(listOf(PaymentResult.Paid("o1", "txn-o1")), sent)
        assertTrue(vm.uiState.value.done)
    }

    @Test
    fun `a declined payment stays open with the error and sends nothing`() = runTest {
        val sent = sentResults()
        repository.payError = PaymentError.InsufficientFunds()
        val vm = PaymentViewModel("o1", repository, results)

        vm.pay()

        assertTrue(vm.uiState.value.error is PaymentError.InsufficientFunds)
        assertFalse(vm.uiState.value.paying)
        assertFalse(vm.uiState.value.done)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `picking another method clears the error`() = runTest {
        repository.payError = PaymentError.Declined()
        val vm = PaymentViewModel("o1", repository, results)
        vm.pay()

        vm.onMethodSelected(PaymentMethod.EWallet)

        assertNull(vm.uiState.value.error)
        assertEquals(PaymentMethod.EWallet, vm.uiState.value.selected)
    }

    @Test
    fun `cancel sends Cancelled and closes`() = runTest {
        val sent = sentResults()
        val vm = PaymentViewModel("o1", repository, results)

        vm.cancel()

        assertEquals(listOf(PaymentResult.Cancelled("o1")), sent)
        assertTrue(vm.uiState.value.done)
    }
}
