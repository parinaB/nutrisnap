package com.nutrisnap.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nutrisnap.presentation.screens.breakdown.NutritionalBreakdownScreen
import com.nutrisnap.presentation.screens.camera.CameraCaptureScreen
import com.nutrisnap.presentation.screens.dashboard.DailyDashboardScreen
import com.nutrisnap.presentation.screens.dietplanner.DietPlannerScreen
import com.nutrisnap.presentation.screens.history.MealHistoryScreen
import com.nutrisnap.presentation.screens.home.HomeScreen
import com.nutrisnap.presentation.screens.onboarding.OnboardingScreen
import com.nutrisnap.presentation.screens.portion.PortionConfirmationScreen
import com.nutrisnap.presentation.screens.profile.ProfileScreen
import com.nutrisnap.presentation.screens.recognition.RecognitionResultsScreen
import com.nutrisnap.presentation.screens.recommendations.RecommendationsScreen
import com.nutrisnap.presentation.screens.search.FoodSearchScreen
import com.nutrisnap.presentation.screens.settings.SettingsScreen
import com.nutrisnap.presentation.screens.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCamera = { navController.navigate(Screen.CameraCapture.route) },
                onNavigateToSearch = { category -> navController.navigate(Screen.FoodSearch.createRoute(category)) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToRecommendations = { navController.navigate(Screen.Recommendations.route) },
                onNavigateToBreakdown = { foodId -> navController.navigate(Screen.NutritionalBreakdown.createRoute(foodId)) }
            )
        }

        composable(Screen.CameraCapture.route) {
            CameraCaptureScreen(
                onNavigateBack = { navController.popBackStack() },
                onImageCaptured = { uri ->
                    val encoded = Uri.encode(uri.toString())
                    navController.navigate(Screen.RecognitionResults.createRoute(encoded))
                }
            )
        }

        composable(
            route = Screen.RecognitionResults.route,
            arguments = listOf(navArgument("imageUri") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            RecognitionResultsScreen(
                onNavigateBack = { navController.popBackStack() },
                onFoodConfirmed = { foodId ->
                    navController.navigate(Screen.PortionConfirmation.createRoute(foodId))
                },
                onManualSearch = {
                    navController.navigate(Screen.FoodSearch.createRoute())
                }
            )
        }

        composable(
            route = Screen.PortionConfirmation.route,
            arguments = listOf(
                navArgument("foodId") { type = NavType.StringType },
                navArgument("category") {
                    type = NavType.StringType
                    defaultValue = "LUNCH"
                }
            )
        ) {
            PortionConfirmationScreen(
                onNavigateBack = { navController.popBackStack() },
                onMealLogged = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onViewFullBreakdown = { foodId ->
                    navController.navigate(Screen.NutritionalBreakdown.createRoute(foodId))
                }
            )
        }

        composable(
            route = Screen.NutritionalBreakdown.route,
            arguments = listOf(navArgument("foodId") { type = NavType.StringType })
        ) {
            NutritionalBreakdownScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MealHistory.route) {
            MealHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDashboard = { date ->
                    navController.navigate(Screen.DailyDashboard.createRoute(date))
                },
                onNavigateToBreakdown = { foodId ->
                    navController.navigate(Screen.NutritionalBreakdown.createRoute(foodId))
                }
            )
        }

        composable(
            route = Screen.DailyDashboard.route,
            arguments = listOf(navArgument("date") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            DailyDashboardScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recommendations.route) {
            RecommendationsScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddFoodToLog = { foodId ->
                    navController.navigate(Screen.PortionConfirmation.createRoute(foodId))
                }
            )
        }

        composable(Screen.DietPlanner.route) {
            DietPlannerScreen(
                onNavigateBack = { navController.popBackStack() },
                onViewFoodBreakdown = { foodId ->
                    navController.navigate(Screen.NutritionalBreakdown.createRoute(foodId))
                }
            )
        }

        composable(
            route = Screen.FoodSearch.route,
            arguments = listOf(navArgument("category") {
                type = NavType.StringType
                defaultValue = "LUNCH"
            })
        ) {
            FoodSearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onFoodSelected = { foodId ->
                    navController.navigate(Screen.PortionConfirmation.createRoute(foodId))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
