package com.example.agenticstarter.feature.home.impl

import com.example.agenticstarter.core.ui.miniapp.MiniApp
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
interface HomeModule {
    /** Declares the set so Home still builds when no feature contributes a tile. */
    @Multibinds
    fun miniApps(): Set<MiniApp>
}
