package com.example.agenticstarter.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.chat.impl.chatEntry
import com.example.agenticstarter.feature.home.api.HomeRoute
import com.example.agenticstarter.feature.home.impl.homeEntry
import com.example.agenticstarter.feature.payment.impl.paymentEntry
import com.example.agenticstarter.feature.settings.impl.settingsEntry
import com.example.agenticstarter.feature.shop.impl.shopEntry

/**
 * The only place that knows every feature's impl module: each feature registers its screens with an `xEntry`
 * function, and features reach each other only through their `api` modules and the shared [Navigator].
 */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(HomeRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    NavDisplay(
        backStack = backStack,
        onBack = navigator::goBack,
        // Order matters: saved-state holder first, then the ViewModel store. Without the second one,
        // hiltViewModel() inside an entry would be scoped to the Activity and never cleared on pop.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            shopEntry(navigator)
            homeEntry(navigator)
            chatEntry(navigator)
            settingsEntry(navigator)
            paymentEntry(navigator)
        },
    )
}
