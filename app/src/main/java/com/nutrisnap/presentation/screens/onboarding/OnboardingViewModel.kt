package com.nutrisnap.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 1,
    val age: String = "28",
    val sex: BiologicalSex = BiologicalSex.MALE,
    val heightCm: String = "172",
    val weightKg: String = "68",
    val activityLevel: PhysicalActivityLevel = PhysicalActivityLevel.SEDENTARY,
    val dietaryGoal: DietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
    val dietaryPreference: DietaryPreference = DietaryPreference.VEGETARIAN,
    val selectedAllergies: Set<Allergen> = emptySet(),
    val intolerancesInput: String = "",
    val dislikesInput: String = "",
    val hasMedicalCondition: Boolean = false,
    val calculatedTarget: NutritionTarget? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        recalculatePreview()
    }

    fun updateAge(age: String) {
        _uiState.update { it.copy(age = age) }
        recalculatePreview()
    }

    fun updateSex(sex: BiologicalSex) {
        _uiState.update { it.copy(sex = sex) }
        recalculatePreview()
    }

    fun updateHeight(height: String) {
        _uiState.update { it.copy(heightCm = height) }
        recalculatePreview()
    }

    fun updateWeight(weight: String) {
        _uiState.update { it.copy(weightKg = weight) }
        recalculatePreview()
    }

    fun updateActivityLevel(level: PhysicalActivityLevel) {
        _uiState.update { it.copy(activityLevel = level) }
        recalculatePreview()
    }

    fun updateDietaryGoal(goal: DietaryGoal) {
        _uiState.update { it.copy(dietaryGoal = goal) }
        recalculatePreview()
    }

    fun updateDietaryPreference(pref: DietaryPreference) {
        _uiState.update { it.copy(dietaryPreference = pref) }
    }

    fun toggleAllergen(allergen: Allergen) {
        _uiState.update { state ->
            val updated = if (state.selectedAllergies.contains(allergen)) {
                state.selectedAllergies - allergen
            } else {
                state.selectedAllergies + allergen
            }
            state.copy(selectedAllergies = updated)
        }
    }

    fun updateIntolerances(intolerances: String) {
        _uiState.update { it.copy(intolerancesInput = intolerances) }
    }

    fun updateDislikes(dislikes: String) {
        _uiState.update { it.copy(dislikesInput = dislikes) }
    }

    fun nextStep() {
        if (_uiState.value.currentStep < 4) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
            recalculatePreview()
        }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 1) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        }
    }

    private fun recalculatePreview() {
        val age = _uiState.value.age.toIntOrNull() ?: 25
        val weight = _uiState.value.weightKg.toDoubleOrNull() ?: 65.0
        val height = _uiState.value.heightCm.toDoubleOrNull() ?: 170.0

        val tempProfile = UserProfile(
            age = age,
            sex = _uiState.value.sex,
            heightCm = height,
            weightKg = weight,
            activityLevel = _uiState.value.activityLevel,
            dietaryGoal = _uiState.value.dietaryGoal,
            dietaryPreference = _uiState.value.dietaryPreference
        )

        val target = NutritionCalculator.calculateDailyTargets(tempProfile)
        _uiState.update { it.copy(calculatedTarget = target) }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val age = _uiState.value.age.toIntOrNull() ?: 25
            val weight = _uiState.value.weightKg.toDoubleOrNull() ?: 65.0
            val height = _uiState.value.heightCm.toDoubleOrNull() ?: 170.0

            val intolerances = _uiState.value.intolerancesInput
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val dislikes = _uiState.value.dislikesInput
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val profile = UserProfile(
                age = age,
                sex = _uiState.value.sex,
                heightCm = height,
                weightKg = weight,
                activityLevel = _uiState.value.activityLevel,
                dietaryGoal = _uiState.value.dietaryGoal,
                dietaryPreference = _uiState.value.dietaryPreference,
                allergies = _uiState.value.selectedAllergies.toList(),
                intolerances = intolerances,
                dislikes = dislikes,
                hasMedicalCondition = _uiState.value.hasMedicalCondition
            )

            try {
                userProfileRepository.saveUserProfile(profile)
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }
}
