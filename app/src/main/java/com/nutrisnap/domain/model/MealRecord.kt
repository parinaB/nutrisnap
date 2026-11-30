package com.nutrisnap.domain.model

data class MealFoodItem(
    val id: Long = 0L,
    val mealRecordId: Long = 0L,
    val foodItemId: String,
    val foodName: String,
    val localName: String? = null,
    val sourceDatabase: String,
    val quantityGrams: Double,
    val measureName: String,
    // Scaled nutritional values for this specific consumed quantity
    val energyKcal: Double?,
    val proteinG: Double?,
    val carbohydrateG: Double?,
    val fatG: Double?,
    val saturatedFatG: Double?,
    val dietaryFibreG: Double?,
    val totalSugarsG: Double?,
    val calciumMg: Double?,
    val ironMg: Double?,
    val sodiumMg: Double?,
    val potassiumMg: Double?,
    val dietaryPreference: DietaryPreference,
    val allergens: List<Allergen> = emptyList()
)

data class MealRecord(
    val id: Long = 0L,
    val mealCategory: MealCategory,
    val date: String, // ISO Date "YYYY-MM-DD"
    val timestamp: Long = System.currentTimeMillis(),
    val items: List<MealFoodItem> = emptyList()
) {
    val totalCalories: Double
        get() = items.mapNotNull { it.energyKcal }.sum()

    val totalProtein: Double
        get() = items.mapNotNull { it.proteinG }.sum()

    val totalCarbs: Double
        get() = items.mapNotNull { it.carbohydrateG }.sum()

    val totalFat: Double
        get() = items.mapNotNull { it.fatG }.sum()

    val totalFibre: Double
        get() = items.mapNotNull { it.dietaryFibreG }.sum()

    val totalCalcium: Double
        get() = items.mapNotNull { it.calciumMg }.sum()

    val totalIron: Double
        get() = items.mapNotNull { it.ironMg }.sum()

    val totalSodium: Double
        get() = items.mapNotNull { it.sodiumMg }.sum()

    val totalPotassium: Double
        get() = items.mapNotNull { it.potassiumMg }.sum()
}
