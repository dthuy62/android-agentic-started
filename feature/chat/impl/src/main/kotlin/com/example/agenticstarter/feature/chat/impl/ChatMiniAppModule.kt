package com.example.agenticstarter.feature.chat.impl

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import com.example.agenticstarter.feature.chat.api.ChatRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** Puts chat on the Home grid. Delete this module to keep the feature off Home. */
@Module
@InstallIn(SingletonComponent::class)
object ChatMiniAppModule {
    @Provides
    @IntoSet
    fun miniApp() =
        MiniApp(title = R.string.chat_title, icon = Icons.AutoMirrored.Filled.Send, route = ChatRoute, order = 10)
}
