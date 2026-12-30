package com.example.fitlifemobile.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitlifemobile.data.model.FoodLogDto
import com.example.fitlifemobile.data.model.FoodLogRequest
import com.example.fitlifemobile.data.model.MealType
import com.example.fitlifemobile.data.repository.FoodRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FoodUiState(
    val isLoading: Boolean = false,
    val selectedDate: String = todayDateString(),
    val logs: List<FoodLogDto> = emptyList(),
    val totalCalories: Int = 0,
    val errorMessage: String? = null,
    val pendingDeleteItem: FoodLogDto? = null
)

fun todayDateString(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date())
}

class FoodViewModel(
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    private var deleteJob: Job? = null

    init {
        loadFoodLogs()
    }

    fun loadFoodLogs(date: String = _uiState.value.selectedDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedDate = date, errorMessage = null) }
            foodRepository.getFoodLogs(date)
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            logs = items,
                            totalCalories = items.sumOf { log -> log.calories }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun addFood(
        name: String,
        calories: Int,
        mealType: MealType,
        logDate: String = _uiState.value.selectedDate
    ) {
        val request = FoodLogRequest(
            foodName = name.trim(),
            calories = calories,
            mealType = mealType.value,
            logDate = logDate
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            foodRepository.addFoodLog(request)
                .onSuccess { loadFoodLogs(logDate) }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateFood(
        id: Int,
        name: String,
        calories: Int,
        mealType: MealType,
        logDate: String = _uiState.value.selectedDate
    ) {
        val request = FoodLogRequest(
            foodName = name.trim(),
            calories = calories,
            mealType = mealType.value,
            logDate = logDate
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            foodRepository.updateFoodLog(id, request)
                .onSuccess { loadFoodLogs(logDate) }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteWithUndo(item: FoodLogDto) {
        deleteJob?.cancel()
        val updatedList = _uiState.value.logs.filterNot { it.id == item.id }
        _uiState.update {
            it.copy(
                logs = updatedList,
                totalCalories = updatedList.sumOf { log -> log.calories },
                pendingDeleteItem = item
            )
        }

        deleteJob = viewModelScope.launch {
            delay(5000L)
            _uiState.update { it.copy(pendingDeleteItem = null) }
            foodRepository.deleteFoodLog(item.id)
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                    loadFoodLogs()
                }
        }
    }

    fun undoDelete() {
        val restored = _uiState.value.pendingDeleteItem ?: return
        deleteJob?.cancel()
        val restoredList = (_uiState.value.logs + restored).sortedBy { it.id }
        _uiState.update {
            it.copy(
                logs = restoredList,
                totalCalories = restoredList.sumOf { log -> log.calories },
                pendingDeleteItem = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

class FoodViewModelFactory(
    private val foodRepository: FoodRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FoodViewModel::class.java)) {
            return FoodViewModel(foodRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}