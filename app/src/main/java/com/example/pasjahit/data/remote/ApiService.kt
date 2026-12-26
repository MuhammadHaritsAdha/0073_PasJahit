package com.example.pasjahit.data.remote

import com.example.pasjahit.data.model.AuthResponse
import com.example.pasjahit.data.model.CreateUserRequest
import com.example.pasjahit.data.model.CustomerRequest
import com.example.pasjahit.data.model.FittingRequest
import com.example.pasjahit.data.model.GarmentModelRequest
import com.example.pasjahit.data.model.LoginRequest
import com.example.pasjahit.data.model.OrderRequest
import com.example.pasjahit.data.model.RefreshTokenRequest
import com.example.pasjahit.data.model.RegisterRequest
import com.example.pasjahit.data.model.UpdateUserRequest
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<AuthResponse>

    @GET("customers")
    suspend fun getCustomers(@Query("search") search: String? = null): Response<JsonElement>

    @POST("customers")
    suspend fun createCustomer(@Body request: CustomerRequest): Response<JsonElement>

    @PUT("customers/{id}")
    suspend fun updateCustomer(@Path("id") id: String, @Body request: CustomerRequest): Response<JsonElement>

    @DELETE("customers/{id}")
    suspend fun deleteCustomer(@Path("id") id: String): Response<JsonElement>

    @GET("garment-models")
    suspend fun getGarmentModels(
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): Response<JsonElement>

    @POST("garment-models")
    suspend fun createGarmentModel(@Body request: GarmentModelRequest): Response<JsonElement>

    @PUT("garment-models/{id}")
    suspend fun updateGarmentModel(@Path("id") id: String, @Body request: GarmentModelRequest): Response<JsonElement>

    @DELETE("garment-models/{id}")
    suspend fun deleteGarmentModel(@Path("id") id: String): Response<JsonElement>

    @GET("orders")
    suspend fun getOrders(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<JsonElement>

    @POST("orders")
    suspend fun createOrder(@Body request: OrderRequest): Response<JsonElement>

    @PUT("orders/{id}")
    suspend fun updateOrder(@Path("id") id: String, @Body request: OrderRequest): Response<JsonElement>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: String): Response<JsonElement>

    @GET("fittings")
    suspend fun getFittings(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<JsonElement>

    @POST("fittings")
    suspend fun createFitting(@Body request: FittingRequest): Response<JsonElement>

    @PUT("fittings/{id}")
    suspend fun updateFitting(@Path("id") id: String, @Body request: FittingRequest): Response<JsonElement>

    @DELETE("fittings/{id}")
    suspend fun deleteFitting(@Path("id") id: String): Response<JsonElement>

    @GET("users")
    suspend fun getUsers(@Query("search") search: String? = null): Response<JsonElement>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<JsonElement>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body request: UpdateUserRequest): Response<JsonElement>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<JsonElement>
}
