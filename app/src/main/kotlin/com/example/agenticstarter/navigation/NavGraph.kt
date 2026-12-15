package com.example.agenticstarter.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.agenticstarter.ui.chat.ChatRoute
import com.example.agenticstarter.ui.chat.ChatScreen
import com.example.agenticstarter.ui.login.LoginRoute
import com.example.agenticstarter.ui.login.LoginScreen
import com.example.agenticstarter.ui.settings.SettingsRoute
import com.example.agenticstarter.ui.settings.SettingsScreen

/**
 * The only place that knows about every feature. Features expose a Route and a Screen;
 * they never reference each other, they only receive callbacks like `onOpenSettings`.
 * Signing in or out does not navigate: MainActivity builds a new AppNavigation for each session.
 */
@Composable
fun AppNavigation(signedIn: Boolean) {
    val backStack = rememberNavBackStack(if (signedIn) ChatRoute else LoginRoute)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        // Order matters: saved-state holder first, then the ViewModel store. Without the second one,
        // hiltViewModel() inside an entry would be scoped to the Activity and never cleared on pop.
        entryDecorators =
        listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider =
        entryProvider {
            entry<LoginRoute> { LoginScreen() }
            entry<ChatRoute> {
                // Guard against a double tap pushing Settings twice.
                ChatScreen(onOpenSettings = {
                    if (backStack.lastOrNull() !=
                        SettingsRoute
                    ) {
                        backStack.add(SettingsRoute)
                    }
                })
            }
            entry<SettingsRoute> { SettingsScreen(onBack = { backStack.removeLastOrNull() }) }
        },
    )
}
