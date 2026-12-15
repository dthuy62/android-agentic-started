package com.example.agenticstarter.feature.chat.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.chat.api.ChatRoute
import com.example.agenticstarter.feature.settings.api.navigateToSettings

/** Registers the chat screen. It opens settings through `feature:settings:api`, never its impl. */
fun EntryProviderScope<NavKey>.chatEntry(navigator: Navigator) {
    entry<ChatRoute> { ChatScreen(onOpenSettings = navigator::navigateToSettings) }
}
