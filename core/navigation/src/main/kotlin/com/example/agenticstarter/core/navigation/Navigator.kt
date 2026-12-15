package com.example.agenticstarter.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * The one back stack, handed to every feature entry. Features open each other through the `navigateToX()`
 * extensions in the other feature's `api` module, never by touching its screens.
 */
class Navigator(private val backStack: NavBackStack<NavKey>) {
    /** Pushes [key] unless it is already on top, so a double tap cannot open a screen twice. */
    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun goBack() {
        backStack.removeLastOrNull()
    }
}
