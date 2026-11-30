package com.nutrisnap.engine

import com.google.common.truth.Truth.assertThat
import com.nutrisnap.domain.engine.RecommendationEngine
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.StandardMeasure
import com.nutrisnap.domain.model.UserProfile
import org.junit.Test

class RecommendationEngineTest {

    private val profile = UserProfile(
        age = 26,
        sex = BiologicalSex.MALE,
        heightCm = 175.0,
        weightKg = 70.0,
        activityLevel = PhysicalActivityLevel.SEDENTARY,
        dietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
        dietaryPreference = DietaryPreference.VEGETARIAN,
        allergies = listOf(Allergen.PEANUTS)
    )

    private val sampleTarget = NutritionTarget(
        bmr = 1600.0,
        tdee = 2100.0,
        targetCalories = 2100,
        targetProteinG = 58.0,
        targetCarbsG = 280.0,
        targetFatG = 58.0,
        targetFibreG = 30.0,
        targetCalciumMg = 1000.0,
        targetIronMg = 19.0,
        targetSodiumMg = 2000.0,
        targetPotassiumMg = 3500.0
    )

    private val paneerFood = FoodItem(
        id = "IFCT_G005",
        name = "Paneer",
        localName = "Cottage Cheese",
        sourceDatabase = "IFCT 2017",
        foodGroup = "Milk & Dairy Products",
        preparationState = PreparationState.RAW,
        energyKcal = 265.0,
        proteinG = 18.3,
        carbohydrateG = 2.1,
        fatG = 20.8,
        saturatedFatG = 12.8,
        dietaryFibreG = 0.0,
        totalSugarsG = 1.9,
        calciumMg = 480.0,
        ironMg = 0.2,
        sodiumMg = 22.0,
        potassiumMg = 110.0,
        dietaryPreference = DietaryPreference.VEGETARIAN,
        allergens = listOf(Allergen.DAIRY),
        standardMeasures = listOf(StandardMeasure("50g portion", 50.0))
    )

    private val guavaFood = FoodItem(
        id = "IFCT_E007",
        name = "Guava",
        localName = "Amrood",
        sourceDatabase = "IFCT 2017",
        foodGroup = "Fruits",
        preparationState = PreparationState.RAW,
        energyKcal = 68.0,
        proteinG = 2.6,
        carbohydrateG = 14.3,
        fatG = 0.9,
        saturatedFatG = 0.2,
        dietaryFibreG = 5.4,
        totalSugarsG = 8.9,
        calciumMg = 18.0,
        ironMg = 0.3,
        sodiumMg = 2.0,
        potassiumMg = 417.0,
        dietaryPreference = DietaryPreference.VEGAN,
        allergens = emptyList(),
        standardMeasures = listOf(StandardMeasure("1 medium guava (130g)", 130.0))
    )

    private val peanutFood = FoodItem(
        id = "IFCT_F004",
        name = "Peanuts",
        localName = "Moongphali",
        sourceDatabase = "IFCT 2017",
        foodGroup = "Nuts & Oilseeds",
        preparationState = PreparationState.ROASTED,
        energyKcal = 567.0,
        proteinG = 25.8,
        carbohydrateG = 16.1,
        fatG = 49.2,
        saturatedFatG = 6.8,
        dietaryFibreG = 8.5,
        totalSugarsG = 4.7,
        calciumMg = 92.0,
        ironMg = 4.58,
        sodiumMg = 18.0,
        potassiumMg = 705.0,
        dietaryPreference = DietaryPreference.VEGAN,
        allergens = listOf(Allergen.PEANUTS)
    )

    @Test
    fun `generateRecommendations recommends protein booster when protein intake is low`() {
        val lowProteinSummary = DailyNutritionSummary(
            date = "2026-11-30",
            target = sampleTarget,
            consumedCalories = 1200.0,
            consumedProtein = 20.0, // Low (target: 58g)
            consumedCarbs = 180.0,
            consumedFat = 30.0,
            consumedFibre = 25.0,
            consumedCalcium = 800.0,
            consumedIron = 15.0,
            consumedSodium = 1200.0,
            consumedPotassium = 2800.0
        )

        val recs = RecommendationEngine.generateRecommendations(
            profile = profile,
            summary = lowProteinSummary,
            availableFoods = listOf(paneerFood, guavaFood, peanutFood)
        )

        // Should recommend Paneer for protein
        val proteinRec = recs.find { it.targetNutrient == "Protein" }
        assertThat(proteinRec).isNotNull()
        assertThat(proteinRec?.foodItem?.name).isEqualTo("Paneer")
        assertThat(proteinRec?.rationale).contains("protein intake (20.0g) is currently below your daily target (58.0g)")
    }

    @Test
    fun `generateRecommendations strictly never suggests foods containing user allergen`() {
        val lowProteinSummary = DailyNutritionSummary(
            date = "2026-11-30",
            target = sampleTarget,
            consumedCalories = 1000.0,
            consumedProtein = 15.0,
            consumedCarbs = 140.0,
            consumedFat = 20.0,
            consumedFibre = 10.0,
            consumedCalcium = 500.0,
            consumedIron = 10.0,
            consumedSodium = 900.0,
            consumedPotassium = 1500.0
        )

        val recs = RecommendationEngine.generateRecommendations(
            profile = profile, // allergic to PEANUTS
            summary = lowProteinSummary,
            availableFoods = listOf(peanutFood, paneerFood, guavaFood)
        )

        // Verifies Peanut is never recommended even though it is high in protein
        val peanutRec = recs.find { it.foodItem.id == "IFCT_F004" }
        assertThat(peanutRec).isNull()
    }
}
