package com.example.agenticstarter.di

import com.example.agenticstarter.BuildConfig
import com.example.agenticstarter.data.network.AuthInterceptor
import com.example.agenticstarter.data.network.ChatNetworkDataSource
import com.example.agenticstarter.data.network.FakeChatNetworkDataSource
import com.example.agenticstarter.data.network.RetrofitChatNetwork
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(auth: AuthInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(auth)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            },
        ).build()

    @Provides
    @Singleton
    fun provideRetrofit(json: Json, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BACKEND_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    /** Providers keep Retrofit unbuilt when there is no backend URL (Retrofit rejects an empty base URL). */
    @Provides
    @Singleton
    fun provideChatNetwork(
        retrofit: Provider<RetrofitChatNetwork>,
        fake: Provider<FakeChatNetworkDataSource>,
    ): ChatNetworkDataSource = if (BuildConfig.BACKEND_URL.isBlank()) fake.get() else retrofit.get()
}
