package com.nutrisnap.engine

import com.google.common.truth.Truth.assertThat
import com.nutrisnap.domain.engine.AllergyFilter
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.UserProfile
import org.junit.Test

class AllergyFilterTest {

    private val baseProfile = UserProfile(
        age = 28,
        sex = BiologicalSex.MALE,
        heightCm = 175.0,
        weightKg = 70.0,
        activityLevel = PhysicalActivityLevel.SEDENTARY,
        dietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
        dietaryPreference = DietaryPreference.VEGETARIAN
    )

    private val peanutItem = FoodItem(
        id = "IFCT_F004",
        name = "Roasted Peanuts",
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

    private val paneerItem = FoodItem(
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
        allergens = listOf(Allergen.DAIRY)
    )

    private val chickenItem = FoodItem(
        id = "IFCT_H003",
        name = "Chicken Breast",
        localName = "Murgh",
        sourceDatabase = "IFCT 2017",
        foodGroup = "Meat & Poultry",
        preparationState = PreparationState.COOKED,
        energyKcal = 165.0,
        proteinG = 31.0,
        carbohydrateG = 0.0,
        fatG = 3.6,
        saturatedFatG = 1.0,
        dietaryFibreG = 0.0,
        totalSugarsG = 0.0,
        calciumMg = 15.0,
        ironMg = 1.0,
        sodiumMg = 74.0,
        potassiumMg = 256.0,
        dietaryPreference = DietaryPreference.NON_VEGETARIAN,
        allergens = emptyList()
    )

    private val eggItem = FoodItem(
        id = "IFCT_H001",
        name = "Boiled Egg",
        localName = "Anda",
        sourceDatabase = "IFCT 2017",
        foodGroup = "Eggs",
        preparationState = PreparationState.BOILED,
        energyKcal = 155.0,
        proteinG = 12.6,
        carbohydrateG = 1.1,
        fatG = 10.6,
        saturatedFatG = 3.3,
        dietaryFibreG = 0.0,
        totalSugarsG = 1.1,
        calciumMg = 50.0,
        ironMg = 1.75,
        sodiumMg = 124.0,
        potassiumMg = 126.0,
        dietaryPreference = DietaryPreference.EGGETARIAN,
        allergens = listOf(Allergen.EGGS)
    )

    @Test
    fun `isSafeForUser strictly rejects foods containing user allergen`() {
        val allergicProfile = baseProfile.copy(allergies = listOf(Allergen.PEANUTS))
        val isSafe = AllergyFilter.isSafeForUser(peanutItem, allergicProfile)
        assertThat(isSafe).isFalse()
    }

    @Test
    fun `isSafeForUser allows food when user has no matching allergen`() {
        val nonAllergicProfile = baseProfile.copy(allergies = listOf(Allergen.GLUTEN))
        val isSafe = AllergyFilter.isSafeForUser(peanutItem, nonAllergicProfile)
        assertThat(isSafe).isTrue()
    }

    @Test
    fun `isSafeForUser excludes meat for vegetarian user`() {
        val vegProfile = baseProfile.copy(dietaryPreference = DietaryPreference.VEGETARIAN)
        val isChickenSafe = AllergyFilter.isSafeForUser(chickenItem, vegProfile)
        assertThat(isChickenSafe).isFalse()

        val isPaneerSafe = AllergyFilter.isSafeForUser(paneerItem, vegProfile)
        assertThat(isPaneerSafe).isTrue()
    }

    @Test
    fun `isSafeForUser excludes dairy and eggs for vegan user`() {
        val veganProfile = baseProfile.copy(dietaryPreference = DietaryPreference.VEGAN)
        val isPaneerSafe = AllergyFilter.isSafeForUser(paneerItem, veganProfile)
        assertThat(isPaneerSafe).isFalse()

        val isEggSafe = AllergyFilter.isSafeForUser(eggItem, veganProfile)
        assertThat(isEggSafe).isFalse()
    }

    @Test
    fun `isSafeForUser excludes disliked foods by keyword`() {
        val dislikeProfile = baseProfile.copy(dislikes = listOf("moongphali"))
        val isPeanutSafe = AllergyFilter.isSafeForUser(peanutItem, dislikeProfile)
        assertThat(isPeanutSafe).isFalse()
    }
}
