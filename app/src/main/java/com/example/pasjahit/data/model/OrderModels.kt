package com.example.pasjahit.data.model

import com.google.gson.annotations.SerializedName

data class CustomerNested(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?
)

data class ModelNested(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?
)

data class Order(
    @SerializedName("id") val id: String?,
    @SerializedName("user_id", alternate = ["userId"]) val userId: String?,
    @SerializedName("customer_id", alternate = ["customerId"]) val customerId: String,
    @SerializedName("model_id", alternate = ["modelId"]) val modelId: String,
    @SerializedName("chest") val chest: Double,
    @SerializedName("waist") val waist: Double,
    @SerializedName("hip") val hip: Double,
    @SerializedName("shoulder") val shoulder: Double,
    @SerializedName("length") val length: Double,
    @SerializedName("price") val price: Double,
    @SerializedName("due_date", alternate = ["dueDate"]) val dueDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("notes") val notes: String?,
    @SerializedName("customer_name", alternate = ["customerName"]) val customerName: String?,
    @SerializedName("model_name", alternate = ["modelName"]) val modelName: String?,
    @SerializedName("customer") val customer: CustomerNested?,
    @SerializedName("garment_model", alternate = ["garmentModel", "model"]) val garmentModel: ModelNested?
)

data class OrderRequest(
    @SerializedName("customer_id") val customerId: String,
    @SerializedName("model_id") val modelId: String,
    @SerializedName("chest") val chest: Double,
    @SerializedName("waist") val waist: Double,
    @SerializedName("hip") val hip: Double,
    @SerializedName("shoulder") val shoulder: Double,
    @SerializedName("length") val length: Double,
    @SerializedName("price") val price: Double,
    @SerializedName("due_date") val dueDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("notes") val notes: String?
)
