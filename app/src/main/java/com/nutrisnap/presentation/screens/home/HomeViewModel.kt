package com.nutrisnap.presentation.screens.home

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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class HomeUiState(
    val selectedDate: String,
    val displayDate: String,
    val summary: DailyNutritionSummary? = null,
    val userProfile: UserProfile? = null,
    val recommendations: List<Recommendation> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    private val foodRepository: FoodRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())

    private val _selectedCalendar = MutableStateFlow(Calendar.getInstance())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = _selectedCalendar.flatMapLatest { calendar ->
        val dateStr = dateFormat.format(calendar.time)
        val displayStr = if (isToday(calendar)) "Today, ${displayFormat.format(calendar.time)}" else displayFormat.format(calendar.time)

        combine(
            mealRepository.getDailySummary(dateStr),
            foodRepository.getAllFoods(),
            userProfileRepository.getUserProfile()
        ) { summary, foods, profile ->
            val recs = if (profile != null && summary != null && foods.isNotEmpty()) {
                RecommendationEngine.generateRecommendations(
                    profile = profile,
                    summary = summary,
                    availableFoods = foods
                )
            } else emptyList()

            HomeUiState(
                selectedDate = dateStr,
                displayDate = displayStr,
                summary = summary,
                userProfile = profile,
                recommendations = recs
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(
            selectedDate = dateFormat.format(Date()),
            displayDate = "Today, ${displayFormat.format(Date())}"
        )
    )

    fun previousDay() {
        val cal = Calendar.getInstance().apply { time = _selectedCalendar.value.time }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        _selectedCalendar.value = cal
    }

    fun nextDay() {
        val cal = Calendar.getInstance().apply { time = _selectedCalendar.value.time }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        _selectedCalendar.value = cal
    }

    fun deleteMealItem(itemId: Long) {
        viewModelScope.launch {
            mealRepository.deleteMealItem(itemId)
        }
    }

    fun deleteMeal(mealId: Long) {
        viewModelScope.launch {
            mealRepository.deleteMeal(mealId)
        }
    }

    private fun isToday(cal: Calendar): Boolean {
        val today = Calendar.getInstance()
        return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }
}
