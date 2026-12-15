package com.example.agenticstarter.feature.shop.api

import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
data object ShopRoute : NavKey

/** Other features open this one through here; they depend on this api module, never on the impl. */
fun Navigator.navigateToShop() = navigate(ShopRoute)
