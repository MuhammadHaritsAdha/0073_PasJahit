package com.example.pasjahit.data.repository

import com.example.pasjahit.data.model.CreateUserRequest
import com.example.pasjahit.data.model.UpdateUserRequest
import com.example.pasjahit.data.model.UserItem
import com.example.pasjahit.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

class UserRepository(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getUsers(search: String? = null): Result<List<UserItem>> {
        return try {
            val response = apiService.getUsers(search)
            if (response.isSuccessful) {
                val element = response.body()
                val list = parseUserList(element)
                Result.success(list)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat data karyawan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createUser(request: CreateUserRequest): Result<UserItem> {
        return try {
            val response = apiService.createUser(request)
            if (response.isSuccessful) {
                val element = response.body()
                val user = parseUser(element)
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("Gagal mengurai data karyawan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menambah karyawan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(id: String, request: UpdateUserRequest): Result<UserItem> {
        return try {
            val response = apiService.updateUser(id, request)
            if (response.isSuccessful) {
                val element = response.body()
                val user = parseUser(element)
                if (user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception("Gagal mengurai data karyawan"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memperbarui karyawan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUser(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteUser(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menghapus karyawan (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseUserList(element: JsonElement?): List<UserItem> {
        if (element == null) return emptyList()
        return try {
            if (element.isJsonArray) {
                val type = object : TypeToken<List<UserItem>>() {}.type
                gson.fromJson(element, type) ?: emptyList()
            } else if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = obj.get("data") ?: obj.get("users")
                if (dataElement != null && dataElement.isJsonArray) {
                    val type = object : TypeToken<List<UserItem>>() {}.type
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

    private fun parseUser(element: JsonElement?): UserItem? {
        if (element == null) return null
        return try {
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = if (obj.has("data")) obj.get("data") else element
                if (dataElement != null && dataElement.isJsonObject) {
                    gson.fromJson(dataElement, UserItem::class.java)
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
