package com.nutrisnap.domain.model

data class StandardMeasure(
    val name: String,
    val gramWeight: Double
)

data class FoodItem(
    val id: String,
    val name: String,
    val localName: String? = null,
    val sourceDatabase: String, // e.g. "IFCT 2017 (ICMR-NIN)" or "USDA FoodData Central"
    val foodGroup: String,      // Cereals, Pulses, Leafy Veg, Dairy, etc.
    val preparationState: PreparationState = PreparationState.COOKED,
    val referenceQuantity: Double = 100.0,
    val measurementUnit: String = "g",
    // Macronutrients per 100g (or per referenceQuantity)
    val energyKcal: Double?,
    val proteinG: Double?,
    val carbohydrateG: Double?,
    val fatG: Double?,
    val saturatedFatG: Double?,
    val dietaryFibreG: Double?,
    val totalSugarsG: Double?,
    // Micronutrients per 100g (or per referenceQuantity)
    val calciumMg: Double?,
    val ironMg: Double?,
    val sodiumMg: Double?,
    val potassiumMg: Double?,
    // Dietary and safety flags
    val dietaryPreference: DietaryPreference,
    val allergens: List<Allergen> = emptyList(),
    val standardMeasures: List<StandardMeasure> = emptyList()
)
