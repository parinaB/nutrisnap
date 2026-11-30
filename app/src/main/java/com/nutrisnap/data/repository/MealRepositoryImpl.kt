package com.nutrisnap.data.repository

import com.nutrisnap.data.local.dao.MealRecordDao
import com.nutrisnap.data.local.entity.MealFoodItemEntity
import com.nutrisnap.data.local.entity.MealRecordEntity
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.model.MealRecord
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.repository.MealRepository
import com.nutrisnap.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepositoryImpl @Inject constructor(
    private val mealRecordDao: MealRecordDao,
    private val userProfileRepository: UserProfileRepository
) : MealRepository {

    override fun getMealsByDate(date: String): Flow<List<MealRecord>> {
        return mealRecordDao.getMealsWithItemsByDate(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getDailySummary(date: String): Flow<DailyNutritionSummary?> {
        val mealsFlow = getMealsByDate(date)
        val profileFlow = userProfileRepository.getUserProfile()

        return combine(mealsFlow, profileFlow) { meals, profile ->
            val target = if (profile != null) {
                NutritionCalculator.calculateDailyTargets(profile)
            } else {
                // Default reference target (ICMR-NIN 2020 65kg reference male sedentary)
                NutritionTarget(
                    bmr = 1500.0,
                    tdee = 2100.0,
                    targetCalories = 2100,
                    targetProteinG = 54.0,
                    targetCarbsG = 280.0,
                    targetFatG = 58.0,
                    targetFibreG = 30.0,
                    targetCalciumMg = 1000.0,
                    targetIronMg = 19.0,
                    targetSodiumMg = 2000.0,
                    targetPotassiumMg = 3500.0
                )
            }

            var calories = 0.0
            var protein = 0.0
            var carbs = 0.0
            var fat = 0.0
            var fibre = 0.0
            var calcium = 0.0
            var iron = 0.0
            var sodium = 0.0
            var potassium = 0.0

            for (meal in meals) {
                calories += meal.totalCalories
                protein += meal.totalProtein
                carbs += meal.totalCarbs
                fat += meal.totalFat
                fibre += meal.totalFibre
                calcium += meal.totalCalcium
                iron += meal.totalIron
                sodium += meal.totalSodium
                potassium += meal.totalPotassium
            }

            DailyNutritionSummary(
                date = date,
                target = target,
                consumedCalories = calories,
                consumedProtein = protein,
                consumedCarbs = carbs,
                consumedFat = fat,
                consumedFibre = fibre,
                consumedCalcium = calcium,
                consumedIron = iron,
                consumedSodium = sodium,
                consumedPotassium = potassium,
                meals = meals
            )
        }
    }

    override suspend fun insertMeal(meal: MealRecord): Long {
        val recordEntity = MealRecordEntity(
            id = meal.id,
            mealCategory = meal.mealCategory,
            date = meal.date,
            timestamp = meal.timestamp
        )
        val recordId = mealRecordDao.insertMealRecord(recordEntity)
        val itemEntities = meal.items.map { MealFoodItemEntity.fromDomain(it, recordId) }
        mealRecordDao.insertMealFoodItems(itemEntities)
        return recordId
    }

    override suspend fun deleteMeal(mealId: Long) {
        mealRecordDao.deleteMealRecord(mealId)
    }

    override suspend fun deleteMealItem(itemId: Long) {
        mealRecordDao.deleteMealFoodItem(itemId)
    }

    override fun getWeeklySummaries(startDate: String, endDate: String): Flow<List<DailyNutritionSummary>> {
        val mealsBetweenFlow = mealRecordDao.getMealsBetweenDates(startDate, endDate)
        val profileFlow = userProfileRepository.getUserProfile()

        return combine(mealsBetweenFlow, profileFlow) { mealsWithItems, profile ->
            val target = if (profile != null) {
                NutritionCalculator.calculateDailyTargets(profile)
            } else {
                NutritionTarget(
                    bmr = 1500.0,
                    tdee = 2100.0,
                    targetCalories = 2100,
                    targetProteinG = 54.0,
                    targetCarbsG = 280.0,
                    targetFatG = 58.0,
                    targetFibreG = 30.0,
                    targetCalciumMg = 1000.0,
                    targetIronMg = 19.0,
                    targetSodiumMg = 2000.0,
                    targetPotassiumMg = 3500.0
                )
            }

            val groupedByDate = mealsWithItems.groupBy { it.mealRecord.date }
            groupedByDate.map { (date, mealEntities) ->
                val meals = mealEntities.map { it.toDomain() }
                DailyNutritionSummary(
                    date = date,
                    target = target,
                    consumedCalories = meals.sumOf { it.totalCalories },
                    consumedProtein = meals.sumOf { it.totalProtein },
                    consumedCarbs = meals.sumOf { it.totalCarbs },
                    consumedFat = meals.sumOf { it.totalFat },
                    consumedFibre = meals.sumOf { it.totalFibre },
                    consumedCalcium = meals.sumOf { it.totalCalcium },
                    consumedIron = meals.sumOf { it.totalIron },
                    consumedSodium = meals.sumOf { it.totalSodium },
                    consumedPotassium = meals.sumOf { it.totalPotassium },
                    meals = meals
                )
            }.sortedBy { it.date }
        }
    }
}
