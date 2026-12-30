package com.example.fitlifemobile.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitlifemobile.data.model.DashboardSummary
import com.example.fitlifemobile.data.repository.FoodRepository
import com.example.fitlifemobile.data.repository.ProfileRepository
import com.example.fitlifemobile.data.repository.WeightRepository
import com.example.fitlifemobile.domain.FitLifeCalculator
import com.example.fitlifemobile.ui.food.todayDateString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val summary: DashboardSummary = DashboardSummary(),
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val profileRepository: ProfileRepository,
    private val foodRepository: FoodRepository,
    private val weightRepository: WeightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profile = profileRepository.getProfile().getOrNull()
            val foods = foodRepository.getFoodLogs(todayDateString()).getOrDefault(emptyList())
            val weights = weightRepository.getWeightLogs().getOrDefault(emptyList())

            val latestWeight = weights.maxByOrNull { w -> w.logDate }?.weightKg ?: profile?.weightKg
            val heightCm = profile?.heightCm

            // Gunakan IMT dari API jika tersedia; jika null, hitung otomatis dari berat & tinggi
            val fallbackBmi = if (latestWeight != null && heightCm != null && heightCm > 0) {
                FitLifeCalculator.calculateBmi(weightKg = latestWeight, heightCm = heightCm)
            } else {
                null
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    summary = DashboardSummary(
                        targetCalories = profile?.targetCalories ?: 2000,
                        consumedCalories = foods.sumOf { f -> f.calories },
                        latestWeightKg = latestWeight,
                        bmi = profile?.bmi ?: fallbackBmi?.bmi,
                        bmiCategory = profile?.bmiCategory ?: fallbackBmi?.category
                    )
                )
            }
        }
    }
}

class DashboardViewModelFactory(
    private val profileRepository: ProfileRepository,
    private val foodRepository: FoodRepository,
    private val weightRepository: WeightRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(profileRepository, foodRepository, weightRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}