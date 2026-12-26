package com.example.pasjahit.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role") val role: String = "tailor"
)

data class RefreshTokenRequest(
    @SerializedName("refreshToken", alternate = ["refresh_token"]) val refreshToken: String
)

data class User(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String
)

data class AuthResponse(
    @SerializedName("accessToken", alternate = ["token", "access_token"]) val accessToken: String?,
    @SerializedName("refreshToken", alternate = ["refresh_token"]) val refreshToken: String?,
    @SerializedName("user") val user: User?,
    @SerializedName("message") val message: String?,
    @SerializedName("error") val error: String?
)
