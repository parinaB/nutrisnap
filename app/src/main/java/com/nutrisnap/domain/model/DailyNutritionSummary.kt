package com.nutrisnap.domain.model

data class DailyNutritionSummary(
    val date: String,
    val target: NutritionTarget,
    val consumedCalories: Double,
    val consumedProtein: Double,
    val consumedCarbs: Double,
    val consumedFat: Double,
    val consumedFibre: Double,
    val consumedCalcium: Double,
    val consumedIron: Double,
    val consumedSodium: Double,
    val consumedPotassium: Double,
    val meals: List<MealRecord> = emptyList()
) {
    val remainingCalories: Double
        get() = (target.targetCalories - consumedCalories).coerceAtLeast(0.0)

    val remainingProtein: Double
        get() = (target.targetProteinG - consumedProtein).coerceAtLeast(0.0)

    val remainingCarbs: Double
        get() = (target.targetCarbsG - consumedCarbs).coerceAtLeast(0.0)

    val remainingFat: Double
        get() = (target.targetFatG - consumedFat).coerceAtLeast(0.0)

    val remainingFibre: Double
        get() = (target.targetFibreG - consumedFibre).coerceAtLeast(0.0)

    val remainingCalcium: Double
        get() = (target.targetCalciumMg - consumedCalcium).coerceAtLeast(0.0)

    val remainingIron: Double
        get() = (target.targetIronMg - consumedIron).coerceAtLeast(0.0)

    val calorieProgress: Float
        get() = if (target.targetCalories > 0) {
            (consumedCalories / target.targetCalories).toFloat().coerceIn(0f, 1.5f)
        } else 0f

    val proteinProgress: Float
        get() = if (target.targetProteinG > 0) {
            (consumedProtein / target.targetProteinG).toFloat().coerceIn(0f, 1.5f)
        } else 0f

    val carbsProgress: Float
        get() = if (target.targetCarbsG > 0) {
            (consumedCarbs / target.targetCarbsG).toFloat().coerceIn(0f, 1.5f)
        } else 0f

    val fatProgress: Float
        get() = if (target.targetFatG > 0) {
            (consumedFat / target.targetFatG).toFloat().coerceIn(0f, 1.5f)
        } else 0f

    val fibreProgress: Float
        get() = if (target.targetFibreG > 0) {
            (consumedFibre / target.targetFibreG).toFloat().coerceIn(0f, 1.5f)
        } else 0f
}
