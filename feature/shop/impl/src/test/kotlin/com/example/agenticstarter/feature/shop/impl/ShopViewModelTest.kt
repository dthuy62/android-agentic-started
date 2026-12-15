package com.example.agenticstarter.feature.shop.impl

import com.example.agenticstarter.core.navigation.NavigationResults
import com.example.agenticstarter.core.testing.MainDispatcherRule
import com.example.agenticstarter.feature.payment.api.PaymentResult
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ShopViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val results = NavigationResults()

    // Lazy: the ViewModel must start collecting after MainDispatcherRule has swapped Dispatchers.Main.
    private val vm by lazy { ShopViewModel(results) }

    @Test
    fun `a Paid result for this order marks it paid`() {
        val orderId = vm.startOrder()

        results.send(PaymentResult.Paid(orderId, "txn"))

        assertEquals(OrderStatus.Paid, vm.uiState.value.status)
    }

    @Test
    fun `a result for another order is ignored`() {
        vm.startOrder()

        results.send(PaymentResult.Paid("someone-else", "txn"))

        assertEquals(OrderStatus.None, vm.uiState.value.status)
    }

    @Test
    fun `a new order clears the last order's status`() {
        val first = vm.startOrder()
        results.send(PaymentResult.Cancelled(first))
        assertEquals(OrderStatus.Cancelled, vm.uiState.value.status)

        vm.startOrder()

        assertEquals(OrderStatus.None, vm.uiState.value.status)
    }
}
