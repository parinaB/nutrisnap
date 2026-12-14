package com.nutrisnap.domain.calculator

import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.MealFoodItem
import java.math.BigDecimal
import java.math.RoundingMode

object PortionScaler {

    /**
     * Mathematically scales a nutrient value from a reference quantity (typically 100g)
     * to the consumed portion in grams:
     * Nutrient_consumed = (nutrient_per_100g * consumed_quantity_in_grams) / 100.0
     *
     * NON-NEGOTIABLE RULE: If a nutrient is null (unavailable in source DB),
     * it must remain null and NOT be converted to 0.0 or a fabricated estimate.
     */
    fun scaleNutrient(
        valuePerReference: Double?,
        consumedGrams: Double,
        referenceQuantity: Double = 100.0
    ): Double? {
        if (valuePerReference == null) return null
        if (consumedGrams <= 0.0 || referenceQuantity <= 0.0) return 0.0

        val scaled = (valuePerReference * consumedGrams) / referenceQuantity
        // Round to 1 decimal place for clean transparency
        return BigDecimal.valueOf(scaled).setScale(1, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Converts a FoodItem and a consumed portion into a MealFoodItem with scaled nutrition.
     */
    fun scaleFoodItem(
        foodItem: FoodItem,
        consumedGrams: Double,
        measureName: String,
        mealRecordId: Long = 0L
    ): MealFoodItem {
        val ref = foodItem.referenceQuantity
        return MealFoodItem(
            mealRecordId = mealRecordId,
            foodItemId = foodItem.id,
            foodName = foodItem.name,
            localName = foodItem.localName,
            sourceDatabase = foodItem.sourceDatabase,
            quantityGrams = consumedGrams,
            measureName = measureName,
            energyKcal = scaleNutrient(foodItem.energyKcal, consumedGrams, ref),
            proteinG = scaleNutrient(foodItem.proteinG, consumedGrams, ref),
            carbohydrateG = scaleNutrient(foodItem.carbohydrateG, consumedGrams, ref),
            fatG = scaleNutrient(foodItem.fatG, consumedGrams, ref),
            saturatedFatG = scaleNutrient(foodItem.saturatedFatG, consumedGrams, ref),
            dietaryFibreG = scaleNutrient(foodItem.dietaryFibreG, consumedGrams, ref),
            totalSugarsG = scaleNutrient(foodItem.totalSugarsG, consumedGrams, ref),
            calciumMg = scaleNutrient(foodItem.calciumMg, consumedGrams, ref),
            ironMg = scaleNutrient(foodItem.ironMg, consumedGrams, ref),
            sodiumMg = scaleNutrient(foodItem.sodiumMg, consumedGrams, ref),
            potassiumMg = scaleNutrient(foodItem.potassiumMg, consumedGrams, ref),
            dietaryPreference = foodItem.dietaryPreference,
            allergens = foodItem.allergens
        )
    }
}
