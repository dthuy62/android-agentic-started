package com.example.agenticstarter.core.network

import javax.inject.Inject
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

private interface ChatApi {
    @GET("messages")
    suspend fun getMessages(): List<NetworkChatMessage>

    @PUT("messages")
    suspend fun putMessages(@Body messages: List<NetworkChatMessage>)
}

/** Talks to the backend at `BuildConfig.BACKEND_URL`. Adjust [ChatApi] to your server's real endpoints. */
class RetrofitChatNetwork @Inject constructor(retrofit: Retrofit) : ChatNetworkDataSource {
    private val api = retrofit.create(ChatApi::class.java)

    override suspend fun loadMessages(): List<NetworkChatMessage> = api.getMessages()

    override suspend fun saveMessages(messages: List<NetworkChatMessage>) = api.putMessages(messages)
}
