package com.nutrisnap.calculator

import com.google.common.truth.Truth.assertThat
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.UserProfile
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun `calculateBmr matches Mifflin-St Jeor formula for reference 65kg male`() {
        // 10 * 65 + 6.25 * 170 - 5 * 25 + 5 = 650 + 1062.5 - 125 + 5 = 1592.5
        val bmr = NutritionCalculator.calculateBmr(
            weightKg = 65.0,
            heightCm = 170.0,
            age = 25,
            sex = BiologicalSex.MALE
        )
        assertThat(bmr).isEqualTo(1592.5)
    }

    @Test
    fun `calculateBmr matches Mifflin-St Jeor formula for reference 55kg female`() {
        // 10 * 55 + 6.25 * 160 - 5 * 25 - 161 = 550 + 1000 - 125 - 161 = 1264.0
        val bmr = NutritionCalculator.calculateBmr(
            weightKg = 55.0,
            heightCm = 160.0,
            age = 25,
            sex = BiologicalSex.FEMALE
        )
        assertThat(bmr).isEqualTo(1264.0)
    }

    @Test
    fun `calculateTdee scales BMR with PAL factors`() {
        // BMR = 1500.0, Sedentary PAL = 1.2 -> TDEE = 1800.0
        val sedentaryTdee = NutritionCalculator.calculateTdee(1500.0, PhysicalActivityLevel.SEDENTARY.palMultiplier)
        assertThat(sedentaryTdee).isEqualTo(1800.0)

        // Moderate PAL = 1.55 -> TDEE = 2325.0
        val moderateTdee = NutritionCalculator.calculateTdee(1500.0, PhysicalActivityLevel.MODERATELY_ACTIVE.palMultiplier)
        assertThat(moderateTdee).isEqualTo(2325.0)
    }

    @Test
    fun `calculateTargetCalories respects safety floors`() {
        // For male with very low TDEE, should not drop below 1500 kcal
        val lowTdeeMale = NutritionCalculator.calculateTargetCalories(
            tdee = 1600.0,
            goal = DietaryGoal.WEIGHT_LOSS, // -450 -> 1150
            sex = BiologicalSex.MALE
        )
        assertThat(lowTdeeMale).isEqualTo(1500)

        // For female with low TDEE, should not drop below 1200 kcal
        val lowTdeeFemale = NutritionCalculator.calculateTargetCalories(
            tdee = 1300.0,
            goal = DietaryGoal.WEIGHT_LOSS, // -450 -> 850
            sex = BiologicalSex.FEMALE
        )
        assertThat(lowTdeeFemale).isEqualTo(1200)
    }

    @Test
    fun `calculateDailyTargets sets ICMR-NIN 2020 RDA targets for 65kg reference male`() {
        val maleProfile = UserProfile(
            age = 30,
            sex = BiologicalSex.MALE,
            heightCm = 172.0,
            weightKg = 65.0,
            activityLevel = PhysicalActivityLevel.SEDENTARY,
            dietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
            dietaryPreference = DietaryPreference.VEGETARIAN
        )

        val target = NutritionCalculator.calculateDailyTargets(maleProfile)

        // ICMR-NIN 2020: 0.83g/kg * 65kg = 53.95 -> 54.0g protein
        assertThat(target.targetProteinG).isEqualTo(54.0)
        // ICMR-NIN 2020 Calcium: 1000 mg
        assertThat(target.targetCalciumMg).isEqualTo(1000.0)
        // ICMR-NIN 2020 Iron for male: 19 mg
        assertThat(target.targetIronMg).isEqualTo(19.0)
        // ICMR-NIN Fibre: 30g
        assertThat(target.targetFibreG).isEqualTo(30.0)
        // Sodium upper limit: 2000 mg
        assertThat(target.targetSodiumMg).isEqualTo(2000.0)
    }

    @Test
    fun `calculateDailyTargets sets higher iron requirement for female reproductive age`() {
        val femaleProfile = UserProfile(
            age = 26,
            sex = BiologicalSex.FEMALE,
            heightCm = 160.0,
            weightKg = 55.0,
            activityLevel = PhysicalActivityLevel.SEDENTARY,
            dietaryGoal = DietaryGoal.WEIGHT_MAINTENANCE,
            dietaryPreference = DietaryPreference.VEGETARIAN
        )

        val target = NutritionCalculator.calculateDailyTargets(femaleProfile)

        // ICMR-NIN 2020 Iron for female: 29 mg (compensating for menstrual losses & bioavailability)
        assertThat(target.targetIronMg).isEqualTo(29.0)
        // Protein: 55 * 0.83 = 45.65 -> 45.7g
        assertThat(target.targetProteinG).isEqualTo(45.7)
    }
}
