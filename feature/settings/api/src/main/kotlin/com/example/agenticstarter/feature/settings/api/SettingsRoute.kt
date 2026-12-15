package com.example.agenticstarter.feature.settings.api

import androidx.navigation3.runtime.NavKey
import com.example.agenticstarter.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute : NavKey

fun Navigator.navigateToSettings() = navigate(SettingsRoute)
