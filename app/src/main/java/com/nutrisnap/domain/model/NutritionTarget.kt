package com.nutrisnap.domain.model

data class NutritionTarget(
    val bmr: Double,
    val tdee: Double,
    val targetCalories: Int,
    val targetProteinG: Double,
    val targetCarbsG: Double,
    val targetFatG: Double,
    val targetFibreG: Double,
    val targetCalciumMg: Double,
    val targetIronMg: Double,
    val targetSodiumMg: Double, // Upper limit < 2000mg
    val targetPotassiumMg: Double,
    val methodologyNote: String = "Calculated using ICMR-NIN 2020 RDA & Mifflin-St Jeor Energy Equation",
    val isClinicalCautionRequired: Boolean = false
)
