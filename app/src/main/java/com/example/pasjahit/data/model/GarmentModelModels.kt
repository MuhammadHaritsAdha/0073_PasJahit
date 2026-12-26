package com.example.pasjahit.data.model

import com.google.gson.annotations.SerializedName

data class GarmentModel(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("base_price", alternate = ["basePrice", "price"]) val basePrice: Double,
    @SerializedName("description") val description: String?,
    @SerializedName("image_url", alternate = ["imageUrl", "image"]) val imageUrl: String?
)

data class GarmentModelRequest(
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("base_price") val basePrice: Double,
    @SerializedName("description") val description: String?,
    @SerializedName("image_url") val imageUrl: String?
)
