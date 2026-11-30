package com.nutrisnap.presentation.screens.dietplanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.engine.DietPlannerEngine
import com.nutrisnap.domain.model.DailyDietPlan
import com.nutrisnap.domain.model.PlannedMeal
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.model.WeeklyDietPlan
import com.nutrisnap.domain.repository.FoodRepository
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class DietPlannerUiState(
    val selectedDayIndex: Int = 1, // 1..7 (Monday..Sunday)
    val weeklyPlan: WeeklyDietPlan? = null,
    val currentDayPlan: DailyDietPlan? = null,
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class DietPlannerViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _selectedDayIndex = MutableStateFlow(1)
    private val _swappedMeals = MutableStateFlow<Map<String, PlannedMeal>>(emptyMap())

    val uiState: StateFlow<DietPlannerUiState> = combine(
        foodRepository.getAllFoods(),
        userProfileRepository.getUserProfile(),
        _selectedDayIndex,
        _swappedMeals
    ) { foods, profile, dayIndex, swappedMap ->
        val weeklyPlan = if (profile != null && foods.isNotEmpty()) {
            val target = NutritionCalculator.calculateDailyTargets(profile)
            val basePlan = DietPlannerEngine.generateWeeklyPlan(profile, target, foods)

            // Apply any user swapped meals
            val modifiedDays = basePlan.days.map { day ->
                var b = day.breakfast
                var l = day.lunch
                var d = day.dinner
                var s = day.snack

                swappedMap[b.id]?.let { b = it }
                swappedMap[l.id]?.let { l = it }
                swappedMap[d.id]?.let { d = it }
                swappedMap[s.id]?.let { s = it }

                day.copy(breakfast = b, lunch = l, dinner = d, snack = s)
            }
            basePlan.copy(days = modifiedDays)
        } else null

        val currentDay = weeklyPlan?.days?.getOrNull(dayIndex - 1)

        DietPlannerUiState(
            selectedDayIndex = dayIndex,
            weeklyPlan = weeklyPlan,
            currentDayPlan = currentDay,
            userProfile = profile
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DietPlannerUiState()
    )

    fun selectDay(index: Int) {
        _selectedDayIndex.value = index
    }

    fun swapMeal(meal: PlannedMeal) {
        val alternative = meal.alternativeOptions.firstOrNull() ?: return
        _swappedMeals.update { current ->
            current + (meal.id to alternative)
        }
    }
}
