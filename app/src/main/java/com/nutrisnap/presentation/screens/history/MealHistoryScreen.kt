package com.nutrisnap.presentation.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.presentation.components.LoggedMealItemRow
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.NutrientCarbs
import com.nutrisnap.presentation.theme.NutrientFat
import com.nutrisnap.presentation.theme.NutrientFibre
import com.nutrisnap.presentation.theme.NutrientProtein
import com.nutrisnap.presentation.theme.OnBackgroundPlum
import com.nutrisnap.presentation.theme.OnSurfacePlum
import com.nutrisnap.presentation.theme.OnSurfaceVariantMuted
import com.nutrisnap.presentation.theme.OutlineSoft
import com.nutrisnap.presentation.theme.PrimaryTerracotta
import com.nutrisnap.presentation.theme.PrimaryTerracottaContainer
import com.nutrisnap.presentation.theme.SecondarySage
import com.nutrisnap.presentation.theme.SurfaceVariantWarm
import com.nutrisnap.presentation.theme.SurfaceWarm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: (String) -> Unit,
    onNavigateToBreakdown: (String) -> Unit,
    viewModel: MealHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val summary = state.summary

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nutrition Journal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Review past meals and trends",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariantMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = OnSurfacePlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigateToDashboard(state.selectedDate) },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PrimaryTerracottaContainer)
                    ) {
                        Icon(
                            Icons.Default.Insights,
                            contentDescription = "Nutrition Analysis",
                            tint = PrimaryTerracotta,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundCream)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Day Navigation Pill
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWarm,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.previousDay() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous Day",
                            tint = PrimaryTerracotta
                        )
                    }
                    Text(
                        text = state.displayDate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundPlum
                    )
                    IconButton(
                        onClick = { viewModel.nextDay() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next Day",
                            tint = PrimaryTerracotta
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Intake Summary Card
            summary?.let { sum ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Daily Intake Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfacePlum
                                )
                                Text(
                                    text = "Energy consumed on this day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantMuted
                                )
                            }
                            Text(
                                text = "${sum.consumedCalories.toInt()} / ${sum.target.targetCalories} kcal",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryTerracotta
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NutrientBadge(name = "Protein", value = "${String.format("%.1f", sum.consumedProtein)}g", color = NutrientProtein)
                            NutrientBadge(name = "Carbs", value = "${String.format("%.1f", sum.consumedCarbs)}g", color = NutrientCarbs)
                            NutrientBadge(name = "Fats", value = "${String.format("%.1f", sum.consumedFat)}g", color = NutrientFat)
                            NutrientBadge(name = "Fibre", value = "${String.format("%.1f", sum.consumedFibre)}g", color = NutrientFibre)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { onNavigateToDashboard(state.selectedDate) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(23.dp)
                        ) {
                            Icon(Icons.Default.Insights, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryTerracotta)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Full Micronutrient Breakdown", color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logged Meals by Category
            Text(
                text = "Meals Logged on This Day",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(10.dp))

            val meals = summary?.meals ?: emptyList()
            if (meals.isEmpty()) {
                Surface(
                    color = SurfaceWarm,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No meals logged on this date.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariantMuted
                        )
                    }
                }
            } else {
                MealCategory.values().forEach { category ->
                    val mealsInCategory = meals.filter { it.mealCategory == category }
                    val items = mealsInCategory.flatMap { it.items }

                    if (items.isNotEmpty()) {
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTerracotta,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        items.forEach { item ->
                            LoggedMealItemRow(
                                item = item,
                                onDelete = { viewModel.deleteMealItem(item.id) },
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable { onNavigateToBreakdown(item.foodItemId) }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weekly Trend Summary
            if (state.weeklySummaries.isNotEmpty()) {
                Text(
                    text = "7-Day Energy Trend",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Text(
                    text = "Daily calories logged over the last week",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariantMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.weeklySummaries.takeLast(7).forEach { daySummary ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${daySummary.consumedCalories.toInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = OnSurfaceVariantMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(((daySummary.consumedCalories / 2500.0) * 80).dp.coerceIn(8.dp, 80.dp))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(PrimaryTerracotta)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = daySummary.date.takeLast(2), // Day number
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnSurfacePlum
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun NutrientBadge(name: String, value: String, color: Color) {
    Surface(
        color = CardPastelVanilla,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariantMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
