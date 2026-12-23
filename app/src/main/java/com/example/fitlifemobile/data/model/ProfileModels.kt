package com.example.fitlifemobile.data.model

import com.google.gson.annotations.SerializedName

data class ProfileDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("gender") val gender: String,
    @SerializedName("age") val age: Int,
    @SerializedName("height_cm") val heightCm: Double,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("activity_level_id") val activityLevelId: Int,
    @SerializedName("goal_id") val goalId: Int,
    @SerializedName("bmi") val bmi: Double? = null,
    @SerializedName("bmi_category") val bmiCategory: String? = null,
    @SerializedName("bmr") val bmr: Int? = null,
    @SerializedName("tdee") val tdee: Int? = null,
    @SerializedName("target_calories") val targetCalories: Int? = null
)

data class ProfileRequest(
    @SerializedName("gender") val gender: String,
    @SerializedName("age") val age: Int,
    @SerializedName("height_cm") val heightCm: Double,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("activity_level_id") val activityLevelId: Int,
    @SerializedName("goal_id") val goalId: Int
)