package com.example.pasjahit.data.repository

import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.CustomerRequest
import com.example.pasjahit.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

class CustomerRepository(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getCustomers(search: String? = null): Result<List<Customer>> {
        return try {
            val response = apiService.getCustomers(search)
            if (response.isSuccessful) {
                val element = response.body()
                val list = parseCustomerList(element)
                Result.success(list)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat data pelanggan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createCustomer(request: CustomerRequest): Result<Customer> {
        return try {
            val response = apiService.createCustomer(request)
            if (response.isSuccessful) {
                val element = response.body()
                val customer = parseCustomer(element)
                if (customer != null) {
                    Result.success(customer)
                } else {
                    Result.failure(Exception("Gagal mengurai data pelanggan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menambah pelanggan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCustomer(id: String, request: CustomerRequest): Result<Customer> {
        return try {
            val response = apiService.updateCustomer(id, request)
            if (response.isSuccessful) {
                val element = response.body()
                val customer = parseCustomer(element)
                if (customer != null) {
                    Result.success(customer)
                } else {
                    Result.failure(Exception("Gagal mengurai data pelanggan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memperbarui pelanggan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomer(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteCustomer(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menghapus pelanggan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseCustomerList(element: JsonElement?): List<Customer> {
        if (element == null) return emptyList()
        return try {
            if (element.isJsonArray) {
                val type = object : TypeToken<List<Customer>>() {}.type
                gson.fromJson(element, type) ?: emptyList()
            } else if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = obj.get("data") ?: obj.get("customers")
                if (dataElement != null && dataElement.isJsonArray) {
                    val type = object : TypeToken<List<Customer>>() {}.type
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

    private fun parseCustomer(element: JsonElement?): Customer? {
        if (element == null) return null
        return try {
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = if (obj.has("data")) obj.get("data") else element
                if (dataElement != null && dataElement.isJsonObject) {
                    gson.fromJson(dataElement, Customer::class.java)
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
