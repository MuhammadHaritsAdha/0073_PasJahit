package com.example.pasjahit.data.repository

import com.example.pasjahit.data.local.SessionManager
import com.example.pasjahit.data.model.AuthResponse
import com.example.pasjahit.data.model.LoginRequest
import com.example.pasjahit.data.model.RegisterRequest
import com.example.pasjahit.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    val accessTokenFlow: Flow<String?> = sessionManager.accessTokenFlow
    val userNameFlow: Flow<String?> = sessionManager.userNameFlow
    val userEmailFlow: Flow<String?> = sessionManager.userEmailFlow
    val userRoleFlow: Flow<String?> = sessionManager.userRoleFlow

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    sessionManager.saveSession(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken,
                        name = body.user?.name,
                        email = body.user?.email,
                        role = body.user?.role
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response body kosong"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Login gagal (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.register(RegisterRequest(name = name, email = email, password = password, role = "tailor"))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    sessionManager.saveSession(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken,
                        name = body.user?.name,
                        email = body.user?.email,
                        role = body.user?.role
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response body kosong"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Registrasi gagal (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            apiService.logout()
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession() // Clear local session even if network call fails
            Result.failure(e)
        }
    }
}
