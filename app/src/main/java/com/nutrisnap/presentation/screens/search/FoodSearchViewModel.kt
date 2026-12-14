package com.nutrisnap.presentation.screens.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.StandardMeasure
import com.nutrisnap.domain.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val categoryFilter: String = "All",
    val preferenceFilter: String = "All",
    val searchResults: List<FoodItem> = emptyList(),
    val mealCategory: MealCategory = MealCategory.LUNCH,
    val isSearchingRemote: Boolean = false,
    val remoteErrorMessage: String? = null
)

@HiltViewModel
class FoodSearchViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val categoryParam: String? = savedStateHandle["category"]
    val mealCategory: MealCategory = try {
        if (categoryParam != null) MealCategory.valueOf(categoryParam) else MealCategory.LUNCH
    } catch (e: Exception) {
        MealCategory.LUNCH
    }

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _categoryFilter = MutableStateFlow("All")
    private val _preferenceFilter = MutableStateFlow("All")
    private val _isSearchingRemote = MutableStateFlow(false)
    private val _remoteError = MutableStateFlow<String?>(null)

    @OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> = combine(
        _query.debounce(200),
        _categoryFilter,
        _preferenceFilter,
        _isSearchingRemote,
        _remoteError
    ) { q, cat, pref, isRemote, error ->
        SearchParam(q, cat, pref, isRemote, error)
    }.flatMapLatest { param ->
        val flow = if (param.query.isBlank()) {
            foodRepository.getAllFoods()
        } else {
            foodRepository.searchFoods(param.query)
        }

        flow.flatMapLatest { list ->
            var filtered = list
            if (param.categoryFilter != "All") {
                filtered = filtered.filter { it.foodGroup.contains(param.categoryFilter, ignoreCase = true) }
            }
            if (param.preferenceFilter != "All") {
                filtered = filtered.filter { it.dietaryPreference.name.equals(param.preferenceFilter, ignoreCase = true) }
            }

            MutableStateFlow(
                SearchUiState(
                    query = param.query,
                    categoryFilter = param.categoryFilter,
                    preferenceFilter = param.preferenceFilter,
                    searchResults = filtered,
                    mealCategory = mealCategory,
                    isSearchingRemote = param.isRemote,
                    remoteErrorMessage = param.error
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState(mealCategory = mealCategory)
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onCategoryFilterChange(category: String) {
        _categoryFilter.value = category
    }

    fun onPreferenceFilterChange(pref: String) {
        _preferenceFilter.value = pref
    }

    fun searchRemoteUsda() {
        val q = _query.value
        if (q.isBlank()) return

        viewModelScope.launch {
            _isSearchingRemote.value = true
            _remoteError.value = null
            val result = foodRepository.searchRemoteUsdaFoods(q)
            _isSearchingRemote.value = false
            if (result.isFailure) {
                _remoteError.value = "USDA search failed or offline: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun addCustomFood(
        name: String,
        calories: Double?,
        protein: Double?,
        carbs: Double?,
        fat: Double?,
        fibre: Double?,
        category: String,
        preference: DietaryPreference,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val customFood = FoodItem(
                id = "CUSTOM_${System.currentTimeMillis()}",
                name = name,
                localName = null,
                sourceDatabase = "User Custom Food",
                foodGroup = category,
                preparationState = PreparationState.COOKED,
                referenceQuantity = 100.0,
                measurementUnit = "g",
                energyKcal = calories,
                proteinG = protein,
                carbohydrateG = carbs,
                fatG = fat,
                saturatedFatG = null,
                dietaryFibreG = fibre,
                totalSugarsG = null,
                calciumMg = null,
                ironMg = null,
                sodiumMg = null,
                potassiumMg = null,
                dietaryPreference = preference,
                allergens = emptyList(),
                standardMeasures = listOf(StandardMeasure("100g portion", 100.0))
            )
            foodRepository.insertFood(customFood)
            onSuccess(customFood.id)
        }
    }

    private data class SearchParam(
        val query: String,
        val categoryFilter: String,
        val preferenceFilter: String,
        val isRemote: Boolean,
        val error: String?
    )
}
