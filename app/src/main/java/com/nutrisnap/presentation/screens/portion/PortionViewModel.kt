package com.nutrisnap.presentation.screens.portion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.calculator.PortionScaler
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.MealFoodItem
import com.nutrisnap.domain.model.MealRecord
import com.nutrisnap.domain.model.StandardMeasure
import com.nutrisnap.domain.repository.FoodRepository
import com.nutrisnap.domain.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class PortionUiState(
    val foodItem: FoodItem? = null,
    val selectedMeasure: StandardMeasure? = null,
    val quantityGrams: Double = 100.0,
    val quantityInput: String = "100",
    val selectedCategory: MealCategory = MealCategory.LUNCH,
    val scaledFoodItem: MealFoodItem? = null,
    val isSaved: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class PortionViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    private val mealRepository: MealRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(PortionUiState())
    val uiState: StateFlow<PortionUiState> = _uiState.asStateFlow()

    init {
        val foodId: String? = savedStateHandle["foodId"]
        val categoryStr: String? = savedStateHandle["category"]

        val category = try {
            if (categoryStr != null) MealCategory.valueOf(categoryStr) else MealCategory.LUNCH
        } catch (e: Exception) {
            MealCategory.LUNCH
        }

        if (foodId != null) {
            loadFoodItem(foodId, category)
        } else {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Food ID not specified") }
        }
    }

    private fun loadFoodItem(foodId: String, category: MealCategory) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val item = foodRepository.getFoodById(foodId).firstOrNull()
            if (item != null) {
                val initialMeasure = item.standardMeasures.firstOrNull()
                val grams = initialMeasure?.gramWeight ?: 100.0
                val measureName = initialMeasure?.name ?: "${grams.toInt()}g"
                val scaled = PortionScaler.scaleFoodItem(item, grams, measureName)

                _uiState.update {
                    it.copy(
                        foodItem = item,
                        selectedMeasure = initialMeasure,
                        quantityGrams = grams,
                        quantityInput = grams.toInt().toString(),
                        selectedCategory = category,
                        scaledFoodItem = scaled,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Food not found in database") }
            }
        }
    }

    fun selectMeasure(measure: StandardMeasure) {
        val food = _uiState.value.foodItem ?: return
        val scaled = PortionScaler.scaleFoodItem(food, measure.gramWeight, measure.name)
        _uiState.update {
            it.copy(
                selectedMeasure = measure,
                quantityGrams = measure.gramWeight,
                quantityInput = measure.gramWeight.toInt().toString(),
                scaledFoodItem = scaled
            )
        }
    }

    fun updateQuantityGrams(gramsStr: String) {
        val grams = gramsStr.toDoubleOrNull() ?: 0.0
        val food = _uiState.value.foodItem ?: return
        val measureName = "Custom (${grams.toInt()}g)"
        val scaled = PortionScaler.scaleFoodItem(food, grams, measureName)
        _uiState.update {
            it.copy(
                quantityInput = gramsStr,
                quantityGrams = grams,
                selectedMeasure = null,
                scaledFoodItem = scaled
            )
        }
    }

    fun updateCategory(category: MealCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun confirmAndLogMeal(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val food = _uiState.value.foodItem ?: return@launch
            val scaled = _uiState.value.scaledFoodItem ?: return@launch
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val mealRecord = MealRecord(
                mealCategory = _uiState.value.selectedCategory,
                date = todayStr,
                timestamp = System.currentTimeMillis(),
                items = listOf(scaled)
            )

            mealRepository.insertMeal(mealRecord)
            _uiState.update { it.copy(isSaved = true) }
            onSuccess()
        }
    }
}
