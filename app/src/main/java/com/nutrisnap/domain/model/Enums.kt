package com.nutrisnap.domain.model

enum class BiologicalSex(val displayName: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class PhysicalActivityLevel(
    val displayName: String,
    val description: String,
    val palMultiplier: Double
) {
    SEDENTARY(
        "Sedentary",
        "Little or no exercise, desk work",
        1.2
    ),
    LIGHTLY_ACTIVE(
        "Lightly Active",
        "Light exercise or sports 1-3 days/week",
        1.375
    ),
    MODERATELY_ACTIVE(
        "Moderately Active",
        "Moderate exercise or sports 3-5 days/week (ICMR-NIN work)",
        1.55
    ),
    VERY_ACTIVE(
        "Heavy / Very Active",
        "Hard exercise, sports, or physical labor 6-7 days/week",
        1.9
    )
}

enum class DietaryGoal(
    val displayName: String,
    val description: String,
    val calorieAdjustment: Int
) {
    WEIGHT_LOSS(
        "Weight Loss",
        "Safe, sustainable caloric deficit (-450 kcal/day)",
        -450
    ),
    WEIGHT_MAINTENANCE(
        "Weight Maintenance",
        "Maintain current weight and optimize nutrient density",
        0
    ),
    WEIGHT_GAIN(
        "Weight Gain",
        "Safe lean mass caloric surplus (+400 kcal/day)",
        400
    ),
    GENERAL_HEALTH(
        "General Nutritional Balance",
        "Meet all micronutrient RDA and balanced macronutrients",
        0
    )
}

enum class DietaryPreference(val displayName: String) {
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    EGGETARIAN("Eggetarian"),
    NON_VEGETARIAN("Non-Vegetarian")
}

enum class Allergen(val displayName: String) {
    GLUTEN("Gluten (Wheat, Barley, Rye)"),
    DAIRY("Dairy (Milk, Paneer, Curd, Ghee)"),
    PEANUTS("Peanuts / Groundnuts"),
    TREE_NUTS("Tree Nuts (Almonds, Cashews, Walnuts)"),
    SOY("Soy & Soy Products"),
    EGGS("Eggs"),
    FISH("Fish"),
    SHELLFISH("Shellfish / Prawns"),
    SESAME("Sesame (Til)"),
    MUSTARD("Mustard")
}

enum class MealCategory(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snacks")
}

enum class PreparationState(val displayName: String) {
    RAW("Raw"),
    COOKED("Cooked"),
    BOILED("Boiled"),
    ROASTED("Roasted"),
    BAKED("Baked"),
    OTHER("Prepared")
}
