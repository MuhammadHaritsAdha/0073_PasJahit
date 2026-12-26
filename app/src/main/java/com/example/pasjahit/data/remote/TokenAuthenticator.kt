package com.example.pasjahit.data.remote

import com.example.pasjahit.data.local.SessionManager
import com.example.pasjahit.data.model.RefreshTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val baseUrl: String
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent infinite loops if refresh request itself returns 401
        if (response.request.url.encodedPath.contains("auth/refresh")) {
            runBlocking { sessionManager.clearSession() }
            return null
        }

        val refreshToken = runBlocking {
            sessionManager.refreshTokenFlow.first()
        }

        if (refreshToken.isNullOrBlank()) {
            runBlocking { sessionManager.clearSession() }
            return null
        }

        try {
            val client = OkHttpClient.Builder().build()
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val apiService = retrofit.create(ApiService::class.java)

            val refreshResponse = runBlocking {
                apiService.refreshToken(RefreshTokenRequest(refreshToken))
            }

            if (refreshResponse.isSuccessful) {
                val body = refreshResponse.body()
                val newAccessToken = body?.accessToken
                val newRefreshToken = body?.refreshToken ?: refreshToken

                if (!newAccessToken.isNullOrBlank()) {
                    runBlocking {
                        sessionManager.updateTokens(newAccessToken, newRefreshToken)
                    }

                    // Retry original request with new access token
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                }
            }
        } catch (_: Exception) {
        }

        runBlocking { sessionManager.clearSession() }
        return null
    }
}
