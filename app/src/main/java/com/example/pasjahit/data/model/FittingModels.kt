package com.example.pasjahit.data.model

import com.google.gson.annotations.SerializedName

data class Fitting(
    @SerializedName("id") val id: String?,
    @SerializedName("order_id", alternate = ["orderId"]) val orderId: String,
    @SerializedName("fitting_date", alternate = ["fittingDate"]) val fittingDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("notes") val notes: String?,
    @SerializedName("customer_name", alternate = ["customerName"]) val customerName: String?,
    @SerializedName("model_name", alternate = ["modelName"]) val modelName: String?
)

data class FittingRequest(
    @SerializedName("order_id") val orderId: String,
    @SerializedName("fitting_date") val fittingDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("notes") val notes: String?
)
