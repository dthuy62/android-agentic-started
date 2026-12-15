package com.example.agenticstarter.core.ui.miniapp

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

/**
 * A tile on the home grid. A feature impl that should show on Home contributes one with Hilt
 * (`@Provides @IntoSet`); Home lists every tile it gets, so adding a mini-app never touches Home.
 */
data class MiniApp(
    @StringRes val title: Int,
    val icon: ImageVector,
    val route: NavKey,
    /** Lower comes first on the grid. */
    val order: Int,
)
