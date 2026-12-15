package com.example.agenticstarter.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.agenticstarter.data.network.AuthGateway
import com.example.agenticstarter.data.network.FakeAuthGateway
import com.example.agenticstarter.data.session.AppDatabaseUserDataStore
import com.example.agenticstarter.data.session.DataStoreSessionStore
import com.example.agenticstarter.data.session.SessionManagerImpl
import com.example.agenticstarter.data.session.SessionPreferences
import com.example.agenticstarter.data.session.SessionStore
import com.example.agenticstarter.domain.session.SessionManager
import com.example.agenticstarter.domain.session.UserDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

// One instance per file in the process, as DataStore requires (a test builds a new Hilt graph per test). A corrupt
// file reads as empty: signed out, and with no data owner the next sign-in clears the local data.
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "session",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    abstract fun bindSessionManager(impl: SessionManagerImpl): SessionManager

    @Binds
    @Singleton
    abstract fun bindSessionStore(impl: DataStoreSessionStore): SessionStore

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
    }
}
