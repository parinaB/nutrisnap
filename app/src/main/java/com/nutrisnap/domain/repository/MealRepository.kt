package com.nutrisnap.domain.repository

import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.model.MealRecord
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    fun getMealsByDate(date: String): Flow<List<MealRecord>>
    fun getDailySummary(date: String): Flow<DailyNutritionSummary?>
    suspend fun insertMeal(meal: MealRecord): Long
    suspend fun deleteMeal(mealId: Long)
    suspend fun deleteMealItem(itemId: Long)
    fun getWeeklySummaries(startDate: String, endDate: String): Flow<List<DailyNutritionSummary>>
}
