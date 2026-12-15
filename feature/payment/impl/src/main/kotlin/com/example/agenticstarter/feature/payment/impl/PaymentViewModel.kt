package com.example.agenticstarter.feature.payment.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.repository.PaymentRepository
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.navigation.NavigationResults
import com.example.agenticstarter.feature.payment.api.PaymentResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class PaymentUiState(
    /** Null while loading, or when loading failed ([error] is then set). */
    val checkout: Checkout? = null,
    val selected: PaymentMethod? = null,
    val paying: Boolean = false,
    val error: DataSourceError? = null,
    /** The result is sent; the screen closes itself (ADR 8: events as state). */
    val done: Boolean = false,
)

/** MVVM-lite. Takes the order id from the route through assisted injection. */
@HiltViewModel(assistedFactory = PaymentViewModel.Factory::class)
class PaymentViewModel @AssistedInject constructor(
    @Assisted private val orderId: String,
    private val repository: PaymentRepository,
    private val results: NavigationResults,
) : ViewModel() {
    private val state = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = state.asStateFlow()

    init {
        load()
    }

    fun load() {
        state.update { it.copy(error = null) }
        viewModelScope.launch {
            repository.checkout(orderId).fold(
                ifLeft = { error -> state.update { it.copy(error = error) } },
                ifRight = { checkout ->
                    state.update { it.copy(checkout = checkout, selected = checkout.methods.firstOrNull()) }
                },
            )
        }
    }

    fun onMethodSelected(method: PaymentMethod) {
        state.update { it.copy(selected = method, error = null) }
    }

    fun pay() {
        val method = state.value.selected ?: return
        if (state.value.paying) return
        state.update { it.copy(paying = true, error = null) }
        viewModelScope.launch {
            repository.pay(orderId, method).fold(
                ifLeft = { error -> state.update { it.copy(paying = false, error = error) } },
                ifRight = { receipt ->
                    results.send(PaymentResult.Paid(orderId, receipt.transactionId))
                    state.update { it.copy(paying = false, done = true) }
                },
            )
        }
    }

    fun cancel() {
        results.send(PaymentResult.Cancelled(orderId))
        state.update { it.copy(done = true) }
    }

    @AssistedFactory
    interface Factory {
        fun create(orderId: String): PaymentViewModel
    }
}
