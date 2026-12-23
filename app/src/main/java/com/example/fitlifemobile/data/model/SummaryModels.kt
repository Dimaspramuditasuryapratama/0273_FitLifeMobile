package com.example.fitlifemobile.data.model

import com.example.fitlifemobile.domain.BmiResult
import com.example.fitlifemobile.domain.CalorieResult

data class CalculationSummary(
    val bmiResult: BmiResult,
    val calorieResult: CalorieResult,
    val goalLabel: String,
    val activityLabel: String
)