package com.example.agenticstarter.feature.payment.impl

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.payment.api.PaymentRoute

/** Registers payment. No Home tile: it is a step inside other mini-apps, opened with `navigateToPayment()`. */
fun EntryProviderScope<NavKey>.paymentEntry(navigator: Navigator) {
    entry<PaymentRoute> { route ->
        PaymentScreen(
            onClose = navigator::goBack,
            viewModel = hiltViewModel<PaymentViewModel, PaymentViewModel.Factory> { it.create(route.orderId) },
        )
    }
}
