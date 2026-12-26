package com.example.pasjahit.data.repository

import com.example.pasjahit.data.model.Order
import com.example.pasjahit.data.model.OrderRequest
import com.example.pasjahit.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

class OrderRepository(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getOrders(search: String? = null, status: String? = null): Result<List<Order>> {
        return try {
            val response = apiService.getOrders(search, status)
            if (response.isSuccessful) {
                val element = response.body()
                val list = parseOrderList(element)
                Result.success(list)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat daftar pesanan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrder(request: OrderRequest): Result<Order> {
        return try {
            val response = apiService.createOrder(request)
            if (response.isSuccessful) {
                val element = response.body()
                val order = parseOrder(element)
                if (order != null) {
                    Result.success(order)
                } else {
                    Result.failure(Exception("Gagal mengurai data pesanan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menambah pesanan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrder(id: String, request: OrderRequest): Result<Order> {
        return try {
            val response = apiService.updateOrder(id, request)
            if (response.isSuccessful) {
                val element = response.body()
                val order = parseOrder(element)
                if (order != null) {
                    Result.success(order)
                } else {
                    Result.failure(Exception("Gagal mengurai data pesanan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memperbarui pesanan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOrder(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteOrder(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menghapus pesanan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseOrderList(element: JsonElement?): List<Order> {
        if (element == null) return emptyList()
        return try {
            if (element.isJsonArray) {
                val type = object : TypeToken<List<Order>>() {}.type
                gson.fromJson(element, type) ?: emptyList()
            } else if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = obj.get("data") ?: obj.get("orders")
                if (dataElement != null && dataElement.isJsonArray) {
                    val type = object : TypeToken<List<Order>>() {}.type
                    gson.fromJson(dataElement, type) ?: emptyList()
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseOrder(element: JsonElement?): Order? {
        if (element == null) return null
        return try {
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = if (obj.has("data")) obj.get("data") else element
                if (dataElement != null && dataElement.isJsonObject) {
                    gson.fromJson(dataElement, Order::class.java)
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
