package com.example.pasjahit.data.repository

import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.GarmentModelRequest
import com.example.pasjahit.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken

class GarmentModelRepository(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getGarmentModels(search: String? = null, category: String? = null): Result<List<GarmentModel>> {
        return try {
            val response = apiService.getGarmentModels(search, category)
            if (response.isSuccessful) {
                val element = response.body()
                val list = parseGarmentModelList(element)
                Result.success(list)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memuat katalog model (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createGarmentModel(request: GarmentModelRequest): Result<GarmentModel> {
        return try {
            val response = apiService.createGarmentModel(request)
            if (response.isSuccessful) {
                val element = response.body()
                val model = parseGarmentModel(element)
                if (model != null) {
                    Result.success(model)
                } else {
                    Result.failure(Exception("Gagal mengurai data model pakaian"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menambah model pakaian (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGarmentModel(id: String, request: GarmentModelRequest): Result<GarmentModel> {
        return try {
            val response = apiService.updateGarmentModel(id, request)
            if (response.isSuccessful) {
                val element = response.body()
                val model = parseGarmentModel(element)
                if (model != null) {
                    Result.success(model)
                } else {
                    Result.failure(Exception("Gagal mengurai data model pakaian"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal memperbarui model pakaian (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGarmentModel(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteGarmentModel(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal menghapus model pakaian (${response.code()})"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseGarmentModelList(element: JsonElement?): List<GarmentModel> {
        if (element == null) return emptyList()
        return try {
            if (element.isJsonArray) {
                val type = object : TypeToken<List<GarmentModel>>() {}.type
                gson.fromJson(element, type) ?: emptyList()
            } else if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = obj.get("data") ?: obj.get("garment_models") ?: obj.get("models")
                if (dataElement != null && dataElement.isJsonArray) {
                    val type = object : TypeToken<List<GarmentModel>>() {}.type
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

    private fun parseGarmentModel(element: JsonElement?): GarmentModel? {
        if (element == null) return null
        return try {
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                val dataElement = if (obj.has("data")) obj.get("data") else element
                if (dataElement != null && dataElement.isJsonObject) {
                    gson.fromJson(dataElement, GarmentModel::class.java)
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
