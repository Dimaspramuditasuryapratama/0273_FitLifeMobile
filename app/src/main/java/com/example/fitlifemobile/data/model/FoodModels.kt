package com.example.fitlifemobile.data.model

import com.google.gson.annotations.SerializedName

enum class MealType(val value: String, val label: String) {
    SARAPAN("sarapan", "Sarapan"),
    MAKAN_SIANG("makan_siang", "Makan Siang"),
    MAKAN_MALAM("makan_malam", "Makan Malam"),
    CAMILAN("camilan", "Camilan");

    companion object {
        fun fromValue(value: String): MealType =
            entries.find { it.value.equals(value, ignoreCase = true) } ?: SARAPAN
    }
}

data class FoodLogDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("food_name") val foodName: String,
    @SerializedName("calories") val calories: Int,
    @SerializedName("meal_type") val mealType: String,
    @SerializedName("log_date") val logDate: String
)

data class FoodLogRequest(
    @SerializedName("food_name") val foodName: String,
    @SerializedName("calories") val calories: Int,
    @SerializedName("meal_type") val mealType: String,
    @SerializedName("log_date") val logDate: String
)