package com.example.pasjahit.data.repository

import com.example.pasjahit.data.model.Fitting
import com.example.pasjahit.data.model.FittingRequest
import com.example.pasjahit.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

class FittingRepository(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getFittings(search: String? = null, status: String? = null): Result<List<Fitting>> {
        return try {
            val response = apiService.getFittings(search, status)
            if (response.isSuccessful) {
                val element = response.body()
                val list = parseFittingList(element)
                Result.success(list)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat jadwal fitting (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createFitting(request: FittingRequest): Result<Fitting> {
        return try {
            val response = apiService.createFitting(request)
            if (response.isSuccessful) {
                val element = response.body()
                val fitting = parseFitting(element)
                if (fitting != null) {
                    Result.success(fitting)
                } else {
                    Result.failure(Exception("Gagal mengurai data jadwal fitting"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menambah jadwal fitting (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateFitting(id: String, request: FittingRequest): Result<Fitting> {
        return try {
            val response = apiService.updateFitting(id, request)
            if (response.isSuccessful) {
                val element = response.body()
                val fitting = parseFitting(element)
                if (fitting != null) {
                    Result.success(fitting)
                } else {
                    Result.failure(Exception("Gagal mengurai data jadwal fitting"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memperbarui jadwal fitting (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFitting(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteFitting(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menghapus jadwal fitting (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseFittingList(element: JsonElement?): List<Fitting> {
        if (element == null) return emptyList()
        return try {
            if (element.isJsonArray) {
                val type = object : TypeToken<List<Fitting>>() {}.type
                gson.fromJson(element, type) ?: emptyList()
            } else if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = obj.get("data") ?: obj.get("fittings")
                if (dataElement != null && dataElement.isJsonArray) {
                    val type = object : TypeToken<List<Fitting>>() {}.type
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

    private fun parseFitting(element: JsonElement?): Fitting? {
        if (element == null) return null
        return try {
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = if (obj.has("data")) obj.get("data") else element
                if (dataElement != null && dataElement.isJsonObject) {
                    gson.fromJson(dataElement, Fitting::class.java)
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
