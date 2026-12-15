package com.example.agenticstarter.feature.shop.impl

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import com.example.agenticstarter.feature.shop.api.ShopRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** Puts shop on the Home grid. Delete this module to keep the feature off Home. */
@Module
@InstallIn(SingletonComponent::class)
object ShopMiniAppModule {
    @Provides
    @IntoSet
    fun miniApp() =
        MiniApp(title = R.string.shop_title, icon = Icons.Default.ShoppingCart, route = ShopRoute, order = 20)
}
