package com.nutrisnap.calculator

import com.google.common.truth.Truth.assertThat
import com.nutrisnap.domain.calculator.PortionScaler
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.PreparationState
import org.junit.Test

class PortionScalerTest {

    private val sampleFood = FoodItem(
        id = "TEST_001",
        name = "Whole Wheat Roti",
        localName = "Phulka",
        sourceDatabase = "IFCT 2017 (ICMR-NIN)",
        foodGroup = "Cereals & Millets",
        preparationState = PreparationState.COOKED,
        referenceQuantity = 100.0,
        measurementUnit = "g",
        energyKcal = 297.0,
        proteinG = 9.4,
        carbohydrateG = 55.8,
        fatG = 3.5,
        saturatedFatG = 0.6,
        dietaryFibreG = 9.8,
        totalSugarsG = 1.5,
        calciumMg = 32.0,
        ironMg = 3.3,
        sodiumMg = 120.0,
        potassiumMg = 260.0,
        dietaryPreference = DietaryPreference.VEGAN,
        allergens = emptyList(),
        standardMeasures = emptyList()
    )

    @Test
    fun `scaleNutrient calculates correct proportional value for 35g portion`() {
        // (297.0 * 35.0) / 100.0 = 103.95 -> 104.0
        val scaledCalories = PortionScaler.scaleNutrient(297.0, 35.0, 100.0)
        assertThat(scaledCalories).isEqualTo(104.0)

        // Protein: (9.4 * 35.0) / 100.0 = 3.29 -> 3.3
        val scaledProtein = PortionScaler.scaleNutrient(9.4, 35.0, 100.0)
        assertThat(scaledProtein).isEqualTo(3.3)
    }

    @Test
    fun `scaleNutrient scales correctly for 150g katori portion`() {
        // (9.4 * 150.0) / 100.0 = 14.1
        val scaledProtein = PortionScaler.scaleNutrient(9.4, 150.0, 100.0)
        assertThat(scaledProtein).isEqualTo(14.1)
    }

    @Test
    fun `scaleNutrient strictly preserves null when source nutrient is unavailable`() {
        // NON-NEGOTIABLE: Never substitute 0.0 or random fake numbers for missing data
        val nullResult = PortionScaler.scaleNutrient(null, 50.0, 100.0)
        assertThat(nullResult).isNull()
    }

    @Test
    fun `scaleNutrient returns zero for zero or negative consumed grams`() {
        val zeroResult = PortionScaler.scaleNutrient(297.0, 0.0, 100.0)
        assertThat(zeroResult).isEqualTo(0.0)

        val negativeResult = PortionScaler.scaleNutrient(297.0, -10.0, 100.0)
        assertThat(negativeResult).isEqualTo(0.0)
    }

    @Test
    fun `scaleFoodItem scales entire food item preserving attributes and references`() {
        val scaledItem = PortionScaler.scaleFoodItem(sampleFood, 70.0, "2 medium rotis (70g)", 101L)

        assertThat(scaledItem.mealRecordId).isEqualTo(101L)
        assertThat(scaledItem.foodItemId).isEqualTo("TEST_001")
        assertThat(scaledItem.foodName).isEqualTo("Whole Wheat Roti")
        assertThat(scaledItem.quantityGrams).isEqualTo(70.0)
        assertThat(scaledItem.measureName).isEqualTo("2 medium rotis (70g)")
        // (297.0 * 70) / 100 = 207.9
        assertThat(scaledItem.energyKcal).isEqualTo(207.9)
        // (9.4 * 70) / 100 = 6.58 -> 6.6
        assertThat(scaledItem.proteinG).isEqualTo(6.6)
    }
}
