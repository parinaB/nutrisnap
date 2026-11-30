package com.nutrisnap.presentation.screens.dietplanner

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.nutrisnap.domain.model.PlannedMeal
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelLavender
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.NutrientCarbs
import com.nutrisnap.presentation.theme.NutrientFat
import com.nutrisnap.presentation.theme.NutrientProtein
import com.nutrisnap.presentation.theme.OnBackgroundPlum
import com.nutrisnap.presentation.theme.OnSurfacePlum
import com.nutrisnap.presentation.theme.OnSurfaceVariantMuted
import com.nutrisnap.presentation.theme.OutlineSoft
import com.nutrisnap.presentation.theme.PrimaryTerracotta
import com.nutrisnap.presentation.theme.PrimaryTerracottaContainer
import com.nutrisnap.presentation.theme.SecondarySage
import com.nutrisnap.presentation.theme.SecondarySageContainer
import com.nutrisnap.presentation.theme.SurfaceVariantWarm
import com.nutrisnap.presentation.theme.SurfaceWarm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietPlannerScreen(
    onNavigateBack: () -> Unit,
    onViewFoodBreakdown: (String) -> Unit,
    viewModel: DietPlannerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val plan = state.currentDayPlan
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Weekly Meal Planner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Curated meal plan aligned with your needs",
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

            // Day Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dayNames.forEachIndexed { index, name ->
                    val dayNum = index + 1
                    val isSelected = state.selectedDayIndex == dayNum
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectDay(dayNum) },
                        label = {
                            Text(
                                name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceWarm,
                            labelColor = OnSurfacePlum,
                            selectedContainerColor = PrimaryTerracottaContainer,
                            selectedLabelColor = PrimaryTerracotta
                        ),
                        border = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Day Plan Totals Card
            plan?.let { day ->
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
                                    text = "${day.dayName} Planned Target",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfacePlum
                                )
                                Text(
                                    text = "Estimated balanced daily fuel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantMuted
                                )
                            }
                            Text(
                                text = "${day.totalCalories.toInt()} kcal",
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
                            PlanMacroBadge("Protein", "${String.format("%.1f", day.totalProtein)}g", NutrientProtein)
                            PlanMacroBadge("Carbs", "${String.format("%.1f", day.totalCarbs)}g", NutrientCarbs)
                            PlanMacroBadge("Healthy Fats", "${String.format("%.1f", day.totalFat)}g", NutrientFat)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Planned Meals
                Text(
                    text = "Planned Meals for the Day",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Spacer(modifier = Modifier.height(10.dp))

                PlannedMealCard(meal = day.breakfast, onSwap = { viewModel.swapMeal(day.breakfast) })
                Spacer(modifier = Modifier.height(12.dp))

                PlannedMealCard(meal = day.lunch, onSwap = { viewModel.swapMeal(day.lunch) })
                Spacer(modifier = Modifier.height(12.dp))

                PlannedMealCard(meal = day.dinner, onSwap = { viewModel.swapMeal(day.dinner) })
                Spacer(modifier = Modifier.height(12.dp))

                PlannedMealCard(meal = day.snack, onSwap = { viewModel.swapMeal(day.snack) })
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun PlanMacroBadge(name: String, value: String, color: Color) {
    Surface(
        color = CardPastelVanilla,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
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

@Composable
private fun PlannedMealCard(
    meal: PlannedMeal,
    onSwap: () -> Unit
) {
    val cardColor = when (meal.category) {
        MealCategory.BREAKFAST -> CardPastelPeach
        MealCategory.LUNCH -> CardPastelVanilla
        MealCategory.DINNER -> CardPastelLavender
        MealCategory.SNACK -> CardPastelSage
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = meal.category.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryTerracotta,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = meal.mealName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfacePlum
                    )
                }

                Surface(
                    color = SurfaceWarm,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${meal.totalCalories.toInt()} kcal",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTerracotta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = meal.description,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariantMuted
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = OutlineSoft.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            // Ingredients List
            meal.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "• ${item.foodItem.name} (${item.measureName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfacePlum
                    )
                    Text(
                        text = "${item.energyKcal.toInt()} kcal • P: ${String.format("%.1f", item.proteinG)}g",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariantMuted
                    )
                }
            }

            if (meal.alternativeOptions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSwap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Icon(Icons.Default.Cached, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryTerracotta)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Swap with Alternative Meal", color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
