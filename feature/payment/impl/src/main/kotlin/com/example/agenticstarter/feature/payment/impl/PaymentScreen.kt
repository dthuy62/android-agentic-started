package com.example.agenticstarter.feature.payment.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.designsystem.theme.Spacing
import com.example.agenticstarter.core.designsystem.theme.adaptiveContentWidth
import com.example.agenticstarter.core.domain.error.PaymentError
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.ui.error.message
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

@Composable
fun PaymentScreen(onClose: () -> Unit, viewModel: PaymentViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onClose() }
    PaymentContent(
        state = state,
        onMethodSelected = viewModel::onMethodSelected,
        onPay = viewModel::pay,
        onRetry = viewModel::load,
        onCancel = viewModel::cancel,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentContent(
    state: PaymentUiState,
    onMethodSelected: (PaymentMethod) -> Unit,
    onPay: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.payment_title)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.payment_close))
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).adaptiveContentWidth().padding(Spacing.md)) {
            val checkout = state.checkout
            when {
                checkout != null -> CheckoutForm(checkout, state, onMethodSelected, onPay)
                state.error != null -> LoadFailed(state.error, onRetry)
                else -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun CheckoutForm(
    checkout: Checkout,
    state: PaymentUiState,
    onMethodSelected: (PaymentMethod) -> Unit,
    onPay: () -> Unit,
) {
    val amount = formatAmount(checkout.amountMinor, checkout.currency)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(stringResource(R.string.payment_amount), style = MaterialTheme.typography.labelLarge)
        Text(amount, style = MaterialTheme.typography.displaySmall)
        Text(
            stringResource(R.string.payment_method),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = Spacing.md),
        )
        Column(Modifier.selectableGroup()) {
            checkout.methods.forEach { method ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = state.selected == method,
                            enabled = !state.paying,
                            role = Role.RadioButton,
                            onClick = { onMethodSelected(method) },
                        ).padding(vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = state.selected == method, onClick = null, enabled = !state.paying)
                    Text(stringResource(method.labelRes()), modifier = Modifier.padding(start = Spacing.sm))
                }
            }
        }
        state.error?.let { Text(it.paymentMessage(), color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onPay,
            enabled = state.selected != null && !state.paying,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.md),
        ) {
            if (state.paying) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.payment_pay, amount))
            }
        }
    }
}

@Composable
private fun LoadFailed(error: DataSourceError, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(error.paymentMessage(), color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.payment_retry)) }
    }
}

/** Payment's own errors first, then the shared texts (ADR 10). */
@Composable
private fun DataSourceError.paymentMessage(): String = when (this) {
    is PaymentError.Declined -> stringResource(R.string.payment_error_declined)
    is PaymentError.InsufficientFunds -> stringResource(R.string.payment_error_insufficient_funds)
    else -> message()
}

private fun PaymentMethod.labelRes(): Int = when (this) {
    PaymentMethod.Card -> R.string.payment_method_card
    PaymentMethod.EWallet -> R.string.payment_method_ewallet
}

/** Formats an amount in minor units for the user's locale, for example "₫49,000" or "$4.90". */
internal fun formatAmount(amountMinor: Long, currencyCode: String): String {
    val currency = Currency.getInstance(currencyCode)
    val digits = currency.defaultFractionDigits.coerceAtLeast(0)
    return NumberFormat.getCurrencyInstance().apply {
        this.currency = currency
        minimumFractionDigits = digits
        maximumFractionDigits = digits
    }.format(BigDecimal.valueOf(amountMinor, digits))
}
