package com.nutrisnap.presentation.screens.recommendations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.engine.RecommendationEngine
import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.Recommendation
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.repository.FoodRepository
import com.nutrisnap.domain.repository.MealRepository
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class RecommendationsUiState(
    val selectedFilter: String = "All",
    val recommendations: List<Recommendation> = emptyList(),
    val filteredRecommendations: List<Recommendation> = emptyList(),
    val userProfile: UserProfile? = null,
    val summary: DailyNutritionSummary? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    private val mealRepository: MealRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("All")
    private val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val uiState: StateFlow<RecommendationsUiState> = combine(
        foodRepository.getAllFoods(),
        mealRepository.getDailySummary(todayStr),
        userProfileRepository.getUserProfile(),
        _selectedFilter
    ) { foods, summary, profile, filter ->
        val recs = if (profile != null && summary != null && foods.isNotEmpty()) {
            RecommendationEngine.generateRecommendations(
                profile = profile,
                summary = summary,
                availableFoods = foods
            )
        } else emptyList()

        val filtered = if (filter == "All") {
            recs
        } else {
            recs.filter { it.targetNutrient.equals(filter, ignoreCase = true) }
        }

        RecommendationsUiState(
            selectedFilter = filter,
            recommendations = recs,
            filteredRecommendations = filtered,
            userProfile = profile,
            summary = summary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecommendationsUiState()
    )

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }
}
