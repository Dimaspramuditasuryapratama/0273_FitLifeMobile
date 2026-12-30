package com.example.fitlifemobile.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitlifemobile.data.model.WeightLogDto
import com.example.fitlifemobile.data.repository.WeightRepository
import com.example.fitlifemobile.ui.food.todayDateString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProgressUiState(
    val isLoading: Boolean = false,
    val logs: List<WeightLogDto> = emptyList(),
    val latestWeight: Double? = null,
    val weightDelta: Double? = null,
    val errorMessage: String? = null
)

class ProgressViewModel(
    private val weightRepository: WeightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        loadWeights()
    }

    fun loadWeights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            weightRepository.getWeightLogs()
                .onSuccess { items ->
                    val sorted = items.sortedBy { it.logDate }
                    val latest = sorted.lastOrNull()?.weightKg
                    val previous = if (sorted.size >= 2) sorted[sorted.size - 2].weightKg else null
                    val delta = if (latest != null && previous != null) latest - previous else null

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            logs = sorted,
                            latestWeight = latest,
                            weightDelta = delta
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun saveWeight(weightKg: Double, logDate: String = todayDateString()) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            weightRepository.saveWeightLog(weightKg, logDate)
                .onSuccess { loadWeights() }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteWeight(id: Int) {
        viewModelScope.launch {
            weightRepository.deleteWeightLog(id)
                .onSuccess { loadWeights() }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

class ProgressViewModelFactory(
    private val weightRepository: WeightRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProgressViewModel::class.java)) {
            return ProgressViewModel(weightRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}