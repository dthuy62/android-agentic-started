package com.example.agenticstarter.feature.shop.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.payment.api.navigateToPayment
import com.example.agenticstarter.feature.shop.api.ShopRoute

/** Registers the shop. It opens payment through `feature:payment:api` and gets the result back from its ViewModel. */
fun EntryProviderScope<NavKey>.shopEntry(navigator: Navigator) {
    entry<ShopRoute> { ShopScreen(onBack = navigator::goBack, onPay = navigator::navigateToPayment) }
}
