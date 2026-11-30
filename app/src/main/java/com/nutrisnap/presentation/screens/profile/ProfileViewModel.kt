package com.nutrisnap.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile? = null,
    val target: NutritionTarget? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = userProfileRepository.getUserProfile().map { profile ->
        val target = profile?.let { NutritionCalculator.calculateDailyTargets(it) }
        ProfileUiState(profile = profile, target = target)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(isLoading = true)
    )
}
