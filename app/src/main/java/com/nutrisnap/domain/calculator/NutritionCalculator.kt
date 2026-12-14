package com.nutrisnap.domain.calculator

import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.UserProfile
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

object NutritionCalculator {

    /**
     * Calculates Basal Metabolic Rate (BMR) using the scientifically validated Mifflin-St Jeor equation.
     * Men: 10 * weight(kg) + 6.25 * height(cm) - 5 * age(years) + 5
     * Women: 10 * weight(kg) + 6.25 * height(cm) - 5 * age(years) - 161
     */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        sex: BiologicalSex
    ): Double {
        if (weightKg <= 0.0 || heightCm <= 0.0 || age <= 0) return 0.0
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val bmr = if (sex == BiologicalSex.MALE) base + 5.0 else base - 161.0
        return BigDecimal.valueOf(bmr).setScale(1, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Calculates Total Daily Energy Expenditure (TDEE) = BMR * PAL Multiplier
     */
    fun calculateTdee(bmr: Double, palMultiplier: Double): Double {
        val tdee = bmr * palMultiplier
        return BigDecimal.valueOf(tdee).setScale(1, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Calculates target daily calories based on TDEE and dietary goals.
     * Enforces health safety floors: >= 1500 kcal for adult men, >= 1200 kcal for adult women.
     */
    fun calculateTargetCalories(
        tdee: Double,
        goal: DietaryGoal,
        sex: BiologicalSex
    ): Int {
        val adjusted = (tdee + goal.calorieAdjustment).roundToInt()
        val minFloor = if (sex == BiologicalSex.MALE) 1500 else 1200
        return adjusted.coerceAtLeast(minFloor)
    }

    /**
     * Generates complete personalised nutritional targets conforming to ICMR-NIN 2020 RDA.
     */
    fun calculateDailyTargets(profile: UserProfile): NutritionTarget {
        val bmr = calculateBmr(profile.weightKg, profile.heightCm, profile.age, profile.sex)
        val tdee = calculateTdee(bmr, profile.activityLevel.palMultiplier)
        val targetCalories = calculateTargetCalories(tdee, profile.dietaryGoal, profile.sex)

        // Protein calculation:
        // ICMR-NIN 2020 RDA recommends 0.83g/kg of body weight for maintenance.
        // For weight loss or muscle building goals, 1.2g/kg ensures lean mass retention.
        val proteinFactor = when (profile.dietaryGoal) {
            DietaryGoal.WEIGHT_LOSS -> 1.2
            DietaryGoal.WEIGHT_GAIN -> 1.3
            DietaryGoal.WEIGHT_MAINTENANCE, DietaryGoal.GENERAL_HEALTH -> 0.83
        }
        val targetProtein = BigDecimal.valueOf(profile.weightKg)
            .multiply(BigDecimal.valueOf(proteinFactor))
            .setScale(1, RoundingMode.HALF_UP).toDouble()

        // Fat calculation:
        // ICMR-NIN recommends 20% - 30% of energy from total fat. We target 25% (midpoint).
        // 1 gram of fat = 9 kcal.
        val fatCalories = targetCalories * 0.25
        val targetFat = BigDecimal.valueOf(fatCalories / 9.0)
            .setScale(1, RoundingMode.HALF_UP).toDouble()

        // Carbohydrates calculation:
        // Remaining calories after protein and fat are allocated to carbs (1g carb = 4 kcal).
        val proteinCalories = targetProtein * 4.0
        val remainingCarbCalories = (targetCalories - (proteinCalories + fatCalories)).coerceAtLeast(0.0)
        val targetCarbs = BigDecimal.valueOf(remainingCarbCalories / 4.0)
            .setScale(1, RoundingMode.HALF_UP).toDouble()

        // Dietary Fibre: ICMR-NIN recommends at least 30-40g/2000 kcal from natural whole foods.
        val targetFibre = 30.0

        // Calcium: ICMR-NIN 2020 RDA is 1000 mg/day for adult men and women.
        val targetCalcium = 1000.0

        // Iron: ICMR-NIN 2020 RDA: 19 mg/day for adult men, 29 mg/day for adult women (reproductive age).
        val targetIron = if (profile.sex == BiologicalSex.MALE) 19.0 else 29.0

        // Sodium: Upper safe intake is < 2000 mg/day (approx 5g salt).
        val targetSodium = 2000.0

        // Potassium: ICMR-NIN 2020 RDA is 3500 mg/day.
        val targetPotassium = 3500.0

        return NutritionTarget(
            bmr = bmr,
            tdee = tdee,
            targetCalories = targetCalories,
            targetProteinG = targetProtein,
            targetCarbsG = targetCarbs,
            targetFatG = targetFat,
            targetFibreG = targetFibre,
            targetCalciumMg = targetCalcium,
            targetIronMg = targetIron,
            targetSodiumMg = targetSodium,
            targetPotassiumMg = targetPotassium,
            isClinicalCautionRequired = profile.hasMedicalCondition
        )
    }
}
