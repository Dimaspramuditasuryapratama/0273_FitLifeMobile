package com.example.fitlifemobile.data.model

data class DashboardSummary(
    val userName: String = "Pengguna",
    val targetCalories: Int = 2000,
    val consumedCalories: Int = 0,
    val latestWeightKg: Double? = null,
    val bmi: Double? = null,
    val bmiCategory: String? = null
) {
    val remainingCalories: Int
        get() = (targetCalories - consumedCalories).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (targetCalories > 0) {
            (consumedCalories.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f)
        } else 0f
}