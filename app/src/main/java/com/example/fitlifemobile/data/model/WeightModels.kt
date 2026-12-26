package com.example.fitlifemobile.data.model

import com.google.gson.annotations.SerializedName

data class WeightLogDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("log_date") val logDate: String
)

data class WeightLogRequest(
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("log_date") val logDate: String
)