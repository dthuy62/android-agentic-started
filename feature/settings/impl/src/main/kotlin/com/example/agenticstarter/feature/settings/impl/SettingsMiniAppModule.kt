package com.example.agenticstarter.feature.settings.impl

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import com.example.agenticstarter.feature.settings.api.SettingsRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** Puts settings on the Home grid. Delete this module to keep the feature off Home. */
@Module
@InstallIn(SingletonComponent::class)
object SettingsMiniAppModule {
    @Provides
    @IntoSet
    fun miniApp() =
        MiniApp(title = R.string.settings_title, icon = Icons.Default.Settings, route = SettingsRoute, order = 100)
}
