package com.example.fitlifemobile.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitlifemobile.data.model.ProfileDto
import com.example.fitlifemobile.data.model.ProfileRequest
import com.example.fitlifemobile.data.repository.ProfileRepository
import com.example.fitlifemobile.domain.ActivityLevel
import com.example.fitlifemobile.domain.Gender
import com.example.fitlifemobile.domain.Goal
import com.example.fitlifemobile.domain.InputValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val profile: ProfileDto? = null,
    val errorMessage: String? = null,
    val ageError: String? = null,
    val heightError: String? = null,
    val weightError: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun saveProfile(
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
                    errorMessage = null
                )
            }
            return
        }

        val request = ProfileRequest(
            gender = gender.name.lowercase(),
            age = ageText.toInt(),
            heightCm = heightText.toDouble(),
            weightKg = weightText.toDouble(),
            activityLevelId = activityLevel.id,
            goalId = goal.id
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    ageError = null,
                    heightError = null,
                    weightError = null
                )
            }
            profileRepository.saveProfile(request)
                .onSuccess { dto ->
                    _uiState.update {
                        it.copy(isLoading = false, isSaved = true, profile = dto)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun clearErrors() {
        _uiState.update {
            it.copy(errorMessage = null, ageError = null, heightError = null, weightError = null)
        }
    }

    fun resetSaved() {
        _uiState.update { it.copy(isSaved = false) }
    }
}

class ProfileViewModelFactory(
    private val profileRepository: ProfileRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(profileRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}