package com.example.agenticstarter.feature.home.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import com.example.agenticstarter.feature.home.api.HomeRoute

/** Registers Home. It opens a mini-app by the route on its tile, so it depends on no other feature. */
fun EntryProviderScope<NavKey>.homeEntry(navigator: Navigator) {
    entry<HomeRoute> { HomeScreen(onOpen = navigator::navigate) }
}
