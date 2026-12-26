package com.example.pasjahit.data.model

import com.google.gson.annotations.SerializedName

data class Customer(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("address") val address: String?
)

data class CustomerRequest(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("address") val address: String?
)
