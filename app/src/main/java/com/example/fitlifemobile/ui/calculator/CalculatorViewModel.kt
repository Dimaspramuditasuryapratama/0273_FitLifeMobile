package com.example.fitlifemobile.ui.calculator

import androidx.lifecycle.ViewModel
import com.example.fitlifemobile.data.model.CalculationSummary
import com.example.fitlifemobile.domain.ActivityLevel
import com.example.fitlifemobile.domain.FitLifeCalculator
import com.example.fitlifemobile.domain.Gender
import com.example.fitlifemobile.domain.Goal
import com.example.fitlifemobile.domain.InputValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalculatorUiState(
    val summary: CalculationSummary? = null,
    val ageError: String? = null,
    val heightError: String? = null,
    val weightError: String? = null
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun calculate(
        gender: Gender,
        ageText: String,
        heightText: String,
        weightText: String,
        activityLevel: ActivityLevel,
        goal: Goal
    ) {
        val ageErr = InputValidators.validateAge(ageText)
        val heightErr = InputValidators.validateHeightCm(heightText)
        val weightErr = InputValidators.validateWeightKg(weightText)

        if (ageErr != null || heightErr != null || weightErr != null) {
            _uiState.update {
                it.copy(
                    ageError = ageErr,
                    heightError = heightErr,
                    weightError = weightErr,
                    summary = null
                )
            }
            return
        }

        val weight = weightText.toDouble()
        val height = heightText.toDouble()
        val age = ageText.toInt()

        val bmi = FitLifeCalculator.calculateBmi(weightKg = weight, heightCm = height)
        val calories = FitLifeCalculator.calculateCalories(
            gender = gender,
            weightKg = weight,
            heightCm = height,
            age = age,
            activityLevel = activityLevel,
            goal = goal
        )

        _uiState.update {
            it.copy(
                ageError = null,
                heightError = null,
                weightError = null,
                summary = CalculationSummary(
                    bmiResult = bmi,
                    calorieResult = calories,
                    goalLabel = goal.label,
                    activityLabel = activityLevel.label
                )
            )
        }
    }

    fun clearErrors() {
        _uiState.update { it.copy(ageError = null, heightError = null, weightError = null) }
    }
}