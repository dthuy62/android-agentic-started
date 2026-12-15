package com.example.agenticstarter.feature.shop.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenticstarter.core.navigation.NavigationResults
import com.example.agenticstarter.feature.payment.api.PaymentResult
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OrderStatus { None, Paid, Cancelled }

@Immutable
data class ShopUiState(val orderId: String? = null, val status: OrderStatus = OrderStatus.None)

/**
 * MVVM-lite. Shows how a mini-app takes a result from payment: it listens from init, because it stays alive under
 * the payment screen, and ignores results for any order but its own.
 */
@HiltViewModel
class ShopViewModel @Inject constructor(results: NavigationResults) : ViewModel() {
    private val state = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            results.results<PaymentResult>()
                .filter { it.orderId == state.value.orderId }
                .collect { result -> state.update { it.copy(status = result.toStatus()) } }
        }
    }

    /**
     * Starts an order and returns its id for payment.
     * shortcut: the id is made here; a real shop gets it from the server's create-order call and, after `Paid`,
     * asks the server for the order's status rather than trusting the result alone.
     */
    fun startOrder(): String {
        val orderId = "order-${UUID.randomUUID()}"
        state.update { ShopUiState(orderId = orderId) }
        return orderId
    }
}

private fun PaymentResult.toStatus() = when (this) {
    is PaymentResult.Paid -> OrderStatus.Paid
    is PaymentResult.Cancelled -> OrderStatus.Cancelled
}
