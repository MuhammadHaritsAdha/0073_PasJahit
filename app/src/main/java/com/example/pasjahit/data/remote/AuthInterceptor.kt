package com.example.pasjahit.data.remote

import com.example.pasjahit.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Skip adding Authorization header for public auth endpoints (login, register, refresh)
        val isAuthEndpoint = path.contains("auth/login") ||
                path.contains("auth/register") ||
                path.contains("auth/refresh")

        val token = SessionManager.cachedAccessToken

        val requestBuilder = originalRequest.newBuilder()
        if (!isAuthEndpoint && !token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
