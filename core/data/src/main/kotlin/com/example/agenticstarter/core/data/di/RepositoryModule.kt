package com.example.agenticstarter.core.data.di

import com.example.agenticstarter.core.data.engine.EchoChatEngine
import com.example.agenticstarter.core.data.error.ErrorReporter
import com.example.agenticstarter.core.data.error.TimberErrorReporter
import com.example.agenticstarter.core.data.repository.ChatRepositoryImpl
import com.example.agenticstarter.core.data.repository.DataStoreSettingsRepository
import com.example.agenticstarter.core.data.repository.PaymentRepositoryImpl
import com.example.agenticstarter.core.domain.engine.ChatEngine
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.domain.repository.PaymentRepository
import com.example.agenticstarter.core.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    abstract fun bindErrorReporter(impl: TimberErrorReporter): ErrorReporter

    @Binds
    abstract fun bindChatEngine(impl: EchoChatEngine): ChatEngine

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindPaymentRepository(impl: PaymentRepositoryImpl): PaymentRepository
}
