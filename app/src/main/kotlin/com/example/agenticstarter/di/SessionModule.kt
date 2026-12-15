package com.example.agenticstarter.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.agenticstarter.data.network.AuthGateway
import com.example.agenticstarter.data.network.FakeAuthGateway
import com.example.agenticstarter.data.session.AppDatabaseUserDataStore
import com.example.agenticstarter.data.session.EncryptedSessionStore
import com.example.agenticstarter.data.session.SessionManagerImpl
import com.example.agenticstarter.data.session.SessionPreferences
import com.example.agenticstarter.data.session.SessionStore
import com.example.agenticstarter.domain.session.SessionManager
import com.example.agenticstarter.domain.session.UserDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

// One instance per file in the process, as DataStore requires (a test builds a new Hilt graph per test).
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    abstract fun bindSessionManager(impl: SessionManagerImpl): SessionManager

    @Binds
    @Singleton
    abstract fun bindSessionStore(impl: EncryptedSessionStore): SessionStore

    // shortcut: always the fake; bind a real gateway (selected by BACKEND_URL like the chat network) with the first
    // auth API.
    @Binds
    abstract fun bindAuthGateway(impl: FakeAuthGateway): AuthGateway

    // Every UserDataStore is bound here or in its own module with @IntoSet (a Konsist test checks it).
    @Binds
    @IntoSet
    abstract fun bindAppDatabaseUserDataStore(impl: AppDatabaseUserDataStore): UserDataStore

    companion object {
        @Provides
        @SessionPreferences
        fun provideSessionPreferences(@ApplicationContext context: Context): DataStore<Preferences> =
            context.sessionDataStore

        @Provides
        @Singleton
        fun provideSessionAead(@ApplicationContext context: Context): Aead {
            AeadConfig.register()
            return AndroidKeysetManager.Builder()
                .withSharedPref(context, "session_keyset", "session_keyset_prefs")
                .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                .withMasterKeyUri("android-keystore://session_master_key")
                .build()
                .keysetHandle
                .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        }
    }
}
