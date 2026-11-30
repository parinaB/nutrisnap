package com.nutrisnap.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.repository.FoodRepository
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val age: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val activityLevel: PhysicalActivityLevel = PhysicalActivityLevel.SEDENTARY,
    val dietaryGoal: DietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
    val dietaryPreference: DietaryPreference = DietaryPreference.VEGETARIAN,
    val usdaApiKey: String = "DEMO_KEY",
    val isSaved: Boolean = false,
    val profile: UserProfile? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val foodRepository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val profile = userProfileRepository.getUserProfile().firstOrNull()
            if (profile != null) {
                _uiState.update {
                    it.copy(
                        age = profile.age.toString(),
                        heightCm = profile.heightCm.toInt().toString(),
                        weightKg = profile.weightKg.toInt().toString(),
                        activityLevel = profile.activityLevel,
                        dietaryGoal = profile.dietaryGoal,
                        dietaryPreference = profile.dietaryPreference,
                        profile = profile
                    )
                }
            }
        }
    }

    fun updateAge(v: String) = _uiState.update { it.copy(age = v) }
    fun updateHeight(v: String) = _uiState.update { it.copy(heightCm = v) }
    fun updateWeight(v: String) = _uiState.update { it.copy(weightKg = v) }
    fun updateActivity(v: PhysicalActivityLevel) = _uiState.update { it.copy(activityLevel = v) }
    fun updateGoal(v: DietaryGoal) = _uiState.update { it.copy(dietaryGoal = v) }
    fun updatePreference(v: DietaryPreference) = _uiState.update { it.copy(dietaryPreference = v) }
    fun updateApiKey(v: String) = _uiState.update { it.copy(usdaApiKey = v) }

    fun saveChanges(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = _uiState.value.profile ?: return@launch
            val updated = current.copy(
                age = _uiState.value.age.toIntOrNull() ?: current.age,
                heightCm = _uiState.value.heightCm.toDoubleOrNull() ?: current.heightCm,
                weightKg = _uiState.value.weightKg.toDoubleOrNull() ?: current.weightKg,
                activityLevel = _uiState.value.activityLevel,
                dietaryGoal = _uiState.value.dietaryGoal,
                dietaryPreference = _uiState.value.dietaryPreference,
                updatedAt = System.currentTimeMillis()
            )
            userProfileRepository.saveUserProfile(updated)
            _uiState.update { it.copy(isSaved = true) }
            onSuccess()
        }
    }
}
