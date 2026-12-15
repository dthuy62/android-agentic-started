package com.example.agenticstarter.data.network

import com.example.agenticstarter.data.session.SessionStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Signs every request with the stored access token. Runs on OkHttp's thread, so blocking on the store is fine.
 * shortcut: a 401 does not refresh the token or call SessionManager.expire(); add an okhttp3.Authenticator that
 * refreshes, and expires the session when the refresh is refused, with the first real auth API.
 */
class AuthInterceptor @Inject constructor(private val sessionStore: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionStore.readSession() }?.accessToken
        val request = chain.request()
        return chain.proceed(
            if (token == null) request else request.newBuilder().header("Authorization", "Bearer $token").build(),
        )
    }
}
