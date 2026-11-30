package com.nutrisnap.domain.model

data class UserProfile(
    val id: Long = 1L,
    val age: Int,
    val sex: BiologicalSex,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: PhysicalActivityLevel,
    val dietaryGoal: DietaryGoal,
    val dietaryPreference: DietaryPreference,
    val allergies: List<Allergen> = emptyList(),
    val intolerances: List<String> = emptyList(),
    val dislikes: List<String> = emptyList(),
    val hasMedicalCondition: Boolean = false,
    val medicalNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val bmi: Double
        get() = if (heightCm > 0) weightKg / ((heightCm / 100) * (heightCm / 100)) else 0.0

    val bmiCategory: String
        get() = when {
            bmi < 18.5 -> "Underweight"
            bmi < 23.0 -> "Normal (Asian Indian)" // ICMR-NIN cut-offs for Asian Indians
            bmi < 25.0 -> "Overweight (Asian Indian)"
            else -> "Obese (Asian Indian)"
        }
}
