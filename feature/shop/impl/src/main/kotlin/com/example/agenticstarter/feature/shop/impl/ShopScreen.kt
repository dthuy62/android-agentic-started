package com.example.agenticstarter.feature.shop.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agenticstarter.core.designsystem.theme.Spacing
import com.example.agenticstarter.core.designsystem.theme.adaptiveContentWidth

@Composable
fun ShopScreen(onBack: () -> Unit, onPay: (orderId: String) -> Unit, viewModel: ShopViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ShopContent(state, onBuy = { onPay(viewModel.startOrder()) }, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopContent(state: ShopUiState, onBuy: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shop_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.shop_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).adaptiveContentWidth().padding(Spacing.md)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(stringResource(R.string.shop_product), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.shop_product_detail), style = MaterialTheme.typography.bodyMedium)
                    statusText(state.status)?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
                    Button(onClick = onBuy, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.shop_buy))
                    }
                }
            }
        }
    }
}

@Composable
private fun statusText(status: OrderStatus): String? = when (status) {
    OrderStatus.None -> null
    OrderStatus.Paid -> stringResource(R.string.shop_status_paid)
    OrderStatus.Cancelled -> stringResource(R.string.shop_status_cancelled)
}
