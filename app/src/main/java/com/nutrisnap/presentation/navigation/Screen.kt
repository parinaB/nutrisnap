package com.nutrisnap.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object CameraCapture : Screen("camera_capture")
    object RecognitionResults : Screen("recognition_results?imageUri={imageUri}") {
        fun createRoute(imageUri: String? = null): String {
            return if (imageUri != null) "recognition_results?imageUri=$imageUri" else "recognition_results"
        }
    }
    object PortionConfirmation : Screen("portion_confirmation/{foodId}?category={category}") {
        fun createRoute(foodId: String, category: String = "LUNCH"): String {
            return "portion_confirmation/$foodId?category=$category"
        }
    }
    object NutritionalBreakdown : Screen("nutritional_breakdown/{foodId}") {
        fun createRoute(foodId: String): String = "nutritional_breakdown/$foodId"
    }
    object MealLogging : Screen("meal_logging/{foodId}?grams={grams}&measure={measure}&category={category}") {
        fun createRoute(foodId: String, grams: Double, measure: String, category: String): String {
            return "meal_logging/$foodId?grams=$grams&measure=$measure&category=$category"
        }
    }
    object MealHistory : Screen("meal_history")
    object DailyDashboard : Screen("daily_dashboard?date={date}") {
        fun createRoute(date: String): String = "daily_dashboard?date=$date"
    }
    object Recommendations : Screen("recommendations")
    object DietPlanner : Screen("diet_planner")
    object FoodSearch : Screen("food_search?category={category}") {
        fun createRoute(category: String = "LUNCH"): String = "food_search?category=$category"
    }
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
