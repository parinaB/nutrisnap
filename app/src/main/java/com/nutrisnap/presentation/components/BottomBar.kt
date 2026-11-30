package com.nutrisnap.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.nutrisnap.presentation.navigation.Screen
import com.nutrisnap.presentation.theme.PrimaryTerracotta
import com.nutrisnap.presentation.theme.PrimaryTerracottaContainer

@Composable
fun NutriSnapBottomBar(
    currentRoute: String?,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(28.dp), spotColor = Color(0x20000000)),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                label = { Text("Home", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium) },
                selected = currentRoute == Screen.Home.route,
                onClick = {
                    if (currentRoute != Screen.Home.route) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryTerracotta,
                    selectedTextColor = PrimaryTerracotta,
                    indicatorColor = PrimaryTerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            NavigationBarItem(
                icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Diary") },
                label = { Text("Diary", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium) },
                selected = currentRoute == Screen.MealHistory.route,
                onClick = {
                    if (currentRoute != Screen.MealHistory.route) {
                        navController.navigate(Screen.MealHistory.route)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryTerracotta,
                    selectedTextColor = PrimaryTerracotta,
                    indicatorColor = PrimaryTerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            NavigationBarItem(
                icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Snap Food") },
                label = { Text("Snap", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                selected = currentRoute == Screen.CameraCapture.route,
                onClick = {
                    navController.navigate(Screen.CameraCapture.route)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = PrimaryTerracotta,
                    indicatorColor = PrimaryTerracotta,
                    unselectedIconColor = PrimaryTerracotta,
                    unselectedTextColor = PrimaryTerracotta
                )
            )

            NavigationBarItem(
                icon = { Icon(Icons.Default.Lightbulb, contentDescription = "Suggestions") },
                label = { Text("Ideas", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium) },
                selected = currentRoute == Screen.Recommendations.route,
                onClick = {
                    if (currentRoute != Screen.Recommendations.route) {
                        navController.navigate(Screen.Recommendations.route)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryTerracotta,
                    selectedTextColor = PrimaryTerracotta,
                    indicatorColor = PrimaryTerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            NavigationBarItem(
                icon = { Icon(Icons.Default.MenuBook, contentDescription = "Nourishment Plan") },
                label = { Text("Plans", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium) },
                selected = currentRoute == Screen.DietPlanner.route,
                onClick = {
                    if (currentRoute != Screen.DietPlanner.route) {
                        navController.navigate(Screen.DietPlanner.route)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryTerracotta,
                    selectedTextColor = PrimaryTerracotta,
                    indicatorColor = PrimaryTerracottaContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
