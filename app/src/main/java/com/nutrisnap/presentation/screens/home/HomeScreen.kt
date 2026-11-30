package com.nutrisnap.presentation.screens.home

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.MealRecord
import com.nutrisnap.presentation.components.CalorieProgressRing
import com.nutrisnap.presentation.components.LoggedMealItemRow
import com.nutrisnap.presentation.components.MacroNutrientProgressBar
import com.nutrisnap.presentation.components.RecommendationCard
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelLavender
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.NutrientCarbs
import com.nutrisnap.presentation.theme.NutrientCarbsContainer
import com.nutrisnap.presentation.theme.NutrientFat
import com.nutrisnap.presentation.theme.NutrientFatContainer
import com.nutrisnap.presentation.theme.NutrientFibre
import com.nutrisnap.presentation.theme.NutrientFibreContainer
import com.nutrisnap.presentation.theme.NutrientProtein
import com.nutrisnap.presentation.theme.NutrientProteinContainer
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
fun HomeScreen(
    onNavigateToCamera: () -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToRecommendations: () -> Unit,
    onNavigateToBreakdown: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val summary = state.summary

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryTerracottaContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = null,
                                tint = PrimaryTerracotta,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "NutriSnap",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundPlum
                            )
                            Text(
                                text = "Nourish your body, effortlessly",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantMuted
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = OnSurfacePlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = OnSurfacePlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundCream)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCamera,
                containerColor = PrimaryTerracotta,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .shadow(elevation = 6.dp, shape = CircleShape, spotColor = PrimaryTerracotta.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Snap Food",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Conversational Date Switcher Pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.displayDate,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Daily Nourishment Journal",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariantMuted
                        )
                    }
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

            Spacer(modifier = Modifier.height(14.dp))

            // Daily Energy & Nutrients Summary Card
            summary?.let { sum ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Today's Energy Balance",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfacePlum
                                )
                                Text(
                                    text = "Your daily nourishment at a glance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        CalorieProgressRing(
                            consumedCalories = sum.consumedCalories,
                            targetCalories = sum.target.targetCalories
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Essential Nutrients Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Essential Nutrients",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfacePlum
                            )
                            Text(
                                text = "Target for your body",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        MacroNutrientProgressBar(
                            name = "Protein",
                            consumed = sum.consumedProtein,
                            target = sum.target.targetProteinG,
                            unit = "g",
                            color = NutrientProtein,
                            containerColor = NutrientProteinContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MacroNutrientProgressBar(
                            name = "Carbohydrates",
                            consumed = sum.consumedCarbs,
                            target = sum.target.targetCarbsG,
                            unit = "g",
                            color = NutrientCarbs,
                            containerColor = NutrientCarbsContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MacroNutrientProgressBar(
                            name = "Healthy Fats",
                            consumed = sum.consumedFat,
                            target = sum.target.targetFatG,
                            unit = "g",
                            color = NutrientFat,
                            containerColor = NutrientFatContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MacroNutrientProgressBar(
                            name = "Dietary Fibre",
                            consumed = sum.consumedFibre,
                            target = sum.target.targetFibreG,
                            unit = "g",
                            color = NutrientFibre,
                            containerColor = NutrientFibreContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Meals Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Your Meals Today",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundPlum
                    )
                    Text(
                        text = "Track what you ate to keep nourishment balanced",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            MealCategory.values().forEach { category ->
                val mealsInCategory = summary?.meals?.filter { it.mealCategory == category } ?: emptyList()
                MealCategoryCard(
                    category = category,
                    meals = mealsInCategory,
                    onAddClick = { onNavigateToSearch(category.name) },
                    onDeleteItem = { itemId -> viewModel.deleteMealItem(itemId) },
                    onItemClick = { foodId -> onNavigateToBreakdown(foodId) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recommendations Teaser
            if (state.recommendations.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Nourishing Ideas for You",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Foods to balance your remaining daily needs",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantMuted
                        )
                    }
                    Text(
                        text = "Explore All",
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryTerracotta,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToRecommendations() }
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                state.recommendations.take(2).forEach { rec ->
                    RecommendationCard(
                        recommendation = rec,
                        onAddClick = { onNavigateToSearch(MealCategory.LUNCH.name) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
private fun MealCategoryCard(
    category: MealCategory,
    meals: List<MealRecord>,
    onAddClick: () -> Unit,
    onDeleteItem: (Long) -> Unit,
    onItemClick: (String) -> Unit
) {
    val items = meals.flatMap { it.items }
    val totalCalories = items.mapNotNull { it.energyKcal }.sum().toInt()

    val (friendlyTitle, friendlySubtitle, cardTint, categoryIcon) = when (category) {
        MealCategory.BREAKFAST -> Quadruple("Morning Fuel", "Breakfast", CardPastelPeach, Icons.Default.WbSunny)
        MealCategory.LUNCH -> Quadruple("Midday Meal", "Lunch", CardPastelVanilla, Icons.Default.Restaurant)
        MealCategory.DINNER -> Quadruple("Evening Dinner", "Dinner", CardPastelLavender, Icons.Default.DinnerDining)
        MealCategory.SNACK -> Quadruple("Healthy Bites", "Snacks", CardPastelSage, Icons.Default.Eco)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardTint),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = PrimaryTerracotta,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = friendlyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                        Text(
                            text = "$friendlySubtitle • ${if (totalCalories > 0) "$totalCalories kcal" else "No food logged yet"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantMuted
                        )
                    }
                }

                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryTerracottaContainer)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to $friendlySubtitle",
                        tint = PrimaryTerracotta,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                items.forEach { item ->
                    LoggedMealItemRow(
                        item = item,
                        onDelete = { onDeleteItem(item.id) },
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .clickable { onItemClick(item.foodItemId) }
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
