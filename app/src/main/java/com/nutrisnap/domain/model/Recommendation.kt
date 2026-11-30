package com.nutrisnap.domain.model

data class Recommendation(
    val id: String,
    val title: String,
    val foodItem: FoodItem,
    val servingSuggestion: String,
    val targetNutrient: String, // "Protein", "Dietary Fibre", "Iron", "Calcium", "Healthy Calories"
    val rationale: String,      // Traceable reason based on user intake vs target
    val nutrientValuePerPortion: Double,
    val nutrientUnit: String,
    val priority: Int = 1       // 1 = High, 2 = Medium, 3 = Balance
)

data class PlannedMealItem(
    val foodItem: FoodItem,
    val quantityGrams: Double,
    val measureName: String,
    val energyKcal: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
)

data class PlannedMeal(
    val id: String,
    val category: MealCategory,
    val mealName: String,
    val description: String,
    val items: List<PlannedMealItem>,
    val alternativeOptions: List<PlannedMeal> = emptyList()
) {
    val totalCalories: Double
        get() = items.sumOf { it.energyKcal }

    val totalProtein: Double
        get() = items.sumOf { it.proteinG }

    val totalCarbs: Double
        get() = items.sumOf { it.carbsG }

    val totalFat: Double
        get() = items.sumOf { it.fatG }
}

data class DailyDietPlan(
    val dayName: String, // "Monday", "Tuesday", etc.
    val dayIndex: Int,   // 1..7
    val breakfast: PlannedMeal,
    val lunch: PlannedMeal,
    val dinner: PlannedMeal,
    val snack: PlannedMeal
) {
    val totalCalories: Double
        get() = breakfast.totalCalories + lunch.totalCalories + dinner.totalCalories + snack.totalCalories

    val totalProtein: Double
        get() = breakfast.totalProtein + lunch.totalProtein + dinner.totalProtein + snack.totalProtein

    val totalCarbs: Double
        get() = breakfast.totalCarbs + lunch.totalCarbs + dinner.totalCarbs + snack.totalCarbs

    val totalFat: Double
        get() = breakfast.totalFat + lunch.totalFat + dinner.totalFat + snack.totalFat
}

data class WeeklyDietPlan(
    val id: String,
    val title: String,
    val description: String,
    val targetCalories: Int,
    val days: List<DailyDietPlan>
)
