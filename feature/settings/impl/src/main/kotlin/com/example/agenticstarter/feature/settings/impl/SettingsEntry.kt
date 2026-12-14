package com.example.agenticstarter.feature.settings.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.settings.api.SettingsRoute

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsRoute> { SettingsScreen(onBack = navigator::goBack) }
}
