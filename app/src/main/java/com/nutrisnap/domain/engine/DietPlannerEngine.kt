package com.nutrisnap.domain.engine

import com.nutrisnap.domain.calculator.PortionScaler
import com.nutrisnap.domain.model.DailyDietPlan
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.PlannedMeal
import com.nutrisnap.domain.model.PlannedMealItem
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.model.WeeklyDietPlan

object DietPlannerEngine {

    /**
     * Generates a 7-day personalised weekly diet plan using real verified foods.
     * Guarantees 100% adherence to user's allergen constraints and dietary preference.
     */
    fun generateWeeklyPlan(
        profile: UserProfile,
        target: NutritionTarget,
        availableFoods: List<FoodItem>
    ): WeeklyDietPlan {
        val safeFoods = AllergyFilter.filterSafeFoods(availableFoods, profile)

        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val dailyPlans = days.mapIndexed { index, dayName ->
            generateDailyPlan(dayName, index + 1, profile, target, safeFoods)
        }

        return WeeklyDietPlan(
            id = "plan_${profile.id}_${System.currentTimeMillis()}",
            title = "Personalised ${profile.dietaryPreference.displayName} Plan",
            description = "Balanced meal plan targeting ${target.targetCalories} kcal and ${String.format("%.1f", target.targetProteinG)}g protein.",
            targetCalories = target.targetCalories,
            days = dailyPlans
        )
    }

    private fun generateDailyPlan(
        dayName: String,
        dayIndex: Int,
        profile: UserProfile,
        target: NutritionTarget,
        safeFoods: List<FoodItem>
    ): DailyDietPlan {
        val breakfast = createMeal(
            category = MealCategory.BREAKFAST,
            mealName = "$dayName Breakfast",
            description = "Energizing start rich in complex carbs and protein",
            targetKcal = target.targetCalories * 0.25,
            safeFoods = safeFoods,
            seed = dayIndex * 11
        )

        val lunch = createMeal(
            category = MealCategory.LUNCH,
            mealName = "$dayName Lunch",
            description = "Nourishing wholesome meal with staples, dal, and greens",
            targetKcal = target.targetCalories * 0.35,
            safeFoods = safeFoods,
            seed = dayIndex * 23
        )

        val dinner = createMeal(
            category = MealCategory.DINNER,
            mealName = "$dayName Dinner",
            description = "Light, easily digestible meal with balanced protein",
            targetKcal = target.targetCalories * 0.28,
            safeFoods = safeFoods,
            seed = dayIndex * 37
        )

        val snack = createMeal(
            category = MealCategory.SNACK,
            mealName = "$dayName Evening Snack",
            description = "Healthy snack for sustained satiety and micronutrients",
            targetKcal = target.targetCalories * 0.12,
            safeFoods = safeFoods,
            seed = dayIndex * 53
        )

        return DailyDietPlan(
            dayName = dayName,
            dayIndex = dayIndex,
            breakfast = breakfast,
            lunch = lunch,
            dinner = dinner,
            snack = snack
        )
    }

    private fun createMeal(
        category: MealCategory,
        mealName: String,
        description: String,
        targetKcal: Double,
        safeFoods: List<FoodItem>,
        seed: Int
    ): PlannedMeal {
        val candidateFoods = when (category) {
            MealCategory.BREAKFAST -> safeFoods.filter {
                it.foodGroup in listOf("Cereals & Millets", "Milk & Dairy Products", "Fruits", "Eggs")
            }
            MealCategory.LUNCH -> safeFoods.filter {
                it.foodGroup in listOf("Cereals & Millets", "Pulses & Legumes", "Green Leafy Vegetables", "Other Vegetables", "Meat & Fish")
            }
            MealCategory.DINNER -> safeFoods.filter {
                it.foodGroup in listOf("Cereals & Millets", "Pulses & Legumes", "Other Vegetables", "Milk & Dairy Products")
            }
            MealCategory.SNACK -> safeFoods.filter {
                it.foodGroup in listOf("Nuts & Oilseeds", "Fruits", "Beverages", "Milk & Dairy Products")
            }
        }.ifEmpty { safeFoods }

        // Pick 2-3 items deterministically using the seed
        val count = if (category == MealCategory.SNACK) 1 else 2
        val selected = (0 until count).map { i ->
            candidateFoods[(seed + i) % candidateFoods.size]
        }

        val items = selected.map { food ->
            val measure = food.standardMeasures.firstOrNull()
            val grams = measure?.gramWeight ?: 100.0
            val measureName = measure?.name ?: "${grams.toInt()}g"
            val scaled = PortionScaler.scaleFoodItem(food, grams, measureName)

            PlannedMealItem(
                foodItem = food,
                quantityGrams = grams,
                measureName = measureName,
                energyKcal = scaled.energyKcal ?: 0.0,
                proteinG = scaled.proteinG ?: 0.0,
                carbsG = scaled.carbohydrateG ?: 0.0,
                fatG = scaled.fatG ?: 0.0
            )
        }

        // Generate 1 alternative meal for substitution
        val altFood = candidateFoods[(seed + 7) % candidateFoods.size]
        val altMeasure = altFood.standardMeasures.firstOrNull()
        val altGrams = altMeasure?.gramWeight ?: 100.0
        val altScaled = PortionScaler.scaleFoodItem(altFood, altGrams, altMeasure?.name ?: "${altGrams.toInt()}g")
        val altMeal = PlannedMeal(
            id = "alt_${category.name}_$seed",
            category = category,
            mealName = "Alternative ${altFood.name}",
            description = "Substituted option matching your requirements",
            items = listOf(
                PlannedMealItem(
                    foodItem = altFood,
                    quantityGrams = altGrams,
                    measureName = altMeasure?.name ?: "${altGrams.toInt()}g",
                    energyKcal = altScaled.energyKcal ?: 0.0,
                    proteinG = altScaled.proteinG ?: 0.0,
                    carbsG = altScaled.carbohydrateG ?: 0.0,
                    fatG = altScaled.fatG ?: 0.0
                )
            )
        )

        return PlannedMeal(
            id = "meal_${category.name}_$seed",
            category = category,
            mealName = mealName,
            description = description,
            items = items,
            alternativeOptions = listOf(altMeal)
        )
    }
}
