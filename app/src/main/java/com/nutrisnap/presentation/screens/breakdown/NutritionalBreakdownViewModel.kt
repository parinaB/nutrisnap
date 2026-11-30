package com.nutrisnap.presentation.screens.breakdown

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BreakdownUiState(
    val foodItem: FoodItem? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class NutritionalBreakdownViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(BreakdownUiState())
    val uiState: StateFlow<BreakdownUiState> = _uiState.asStateFlow()

    init {
        val foodId: String? = savedStateHandle["foodId"]
        if (foodId != null) {
            viewModelScope.launch {
                val item = foodRepository.getFoodById(foodId).firstOrNull()
                if (item != null) {
                    _uiState.value = BreakdownUiState(foodItem = item, isLoading = false)
                } else {
                    _uiState.value = BreakdownUiState(isLoading = false, errorMessage = "Food not found")
                }
            }
        } else {
            _uiState.value = BreakdownUiState(isLoading = false, errorMessage = "Invalid Food ID")
        }
    }
}
