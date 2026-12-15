package com.example.agenticstarter.feature.home.impl

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import kotlinx.collections.immutable.persistentListOf

data class TestRoute(val name: String) : NavKey

// Platform strings stand in for titles: Home's tests must not depend on other features.
val testMiniApps = persistentListOf(
    MiniApp(android.R.string.copy, Icons.Default.ShoppingCart, TestRoute("shop"), order = 1),
    MiniApp(android.R.string.paste, Icons.Default.Call, TestRoute("call"), order = 2),
    MiniApp(android.R.string.cut, Icons.Default.Person, TestRoute("profile"), order = 3),
    MiniApp(android.R.string.selectAll, Icons.Default.Favorite, TestRoute("rewards"), order = 4),
)
