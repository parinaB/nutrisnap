package com.nutrisnap.presentation.screens.portion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.presentation.components.AttributionBadge
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.NutrientCarbs
import com.nutrisnap.presentation.theme.NutrientFat
import com.nutrisnap.presentation.theme.NutrientFibre
import com.nutrisnap.presentation.theme.NutrientMinerals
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PortionConfirmationScreen(
    onNavigateBack: () -> Unit,
    onMealLogged: () -> Unit,
    onViewFullBreakdown: (String) -> Unit,
    viewModel: PortionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val food = state.foodItem
    val scaled = state.scaledFoodItem

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Portion & Nourishment",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Confirm serving size to log meal",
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
        },
        bottomBar = {
            Surface(
                color = SurfaceWarm,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.confirmAndLogMeal(onSuccess = onMealLogged) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryTerracotta,
                            contentColor = Color.White
                        ),
                        enabled = food != null && scaled != null && state.quantityGrams > 0
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log ${scaled?.energyKcal?.toInt() ?: 0} kcal to ${state.selectedCategory.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryTerracotta)
            }
        } else if (food != null && scaled != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Food Header Card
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = food.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfacePlum
                                )
                                if (!food.localName.isNullOrBlank()) {
                                    Text(
                                        text = food.localName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariantMuted
                                    )
                                }
                            }
                            AttributionBadge(sourceDatabase = food.sourceDatabase)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${food.foodGroup} • ${food.preparationState.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantMuted
                            )
                            Text(
                                text = "View Full Breakdown →",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryTerracotta,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onViewFullBreakdown(food.id) }
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Meal Category Selector
                Text(
                    text = "When Did You Enjoy This?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealCategory.values().forEach { cat ->
                        val isSelected = state.selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateCategory(cat) },
                            label = {
                                Text(
                                    cat.displayName,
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

                Spacer(modifier = Modifier.height(20.dp))

                // Standard Measures Selector
                if (food.standardMeasures.isNotEmpty()) {
                    Text(
                        text = "Common Serving Sizes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundPlum
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        food.standardMeasures.forEach { measure ->
                            val isSelected = state.selectedMeasure?.name == measure.name
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectMeasure(measure) },
                                label = {
                                    Text(
                                        text = "${measure.name} (${measure.gramWeight.toInt()}g)",
                                        style = MaterialTheme.typography.labelSmall,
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
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Gram Weight Stepper & Input
                Text(
                    text = "Or Adjust Exact Weight",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            val newGrams = (state.quantityGrams - 10.0).coerceAtLeast(5.0)
                            viewModel.updateQuantityGrams(newGrams.toInt().toString())
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Decrease 10g",
                            tint = PrimaryTerracotta
                        )
                    }

                    OutlinedTextField(
                        value = state.quantityInput,
                        onValueChange = { viewModel.updateQuantityGrams(it) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        suffix = {
                            Text(
                                "grams",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantMuted
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceWarm,
                            unfocusedContainerColor = SurfaceWarm,
                            focusedBorderColor = PrimaryTerracotta,
                            unfocusedBorderColor = OutlineSoft
                        )
                    )

                    IconButton(
                        onClick = {
                            val newGrams = state.quantityGrams + 10.0
                            viewModel.updateQuantityGrams(newGrams.toInt().toString())
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceWarm)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Increase 10g",
                            tint = PrimaryTerracotta
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Live Dynamic Scaled Nutrition Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardPastelPeach),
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
                                    text = "Nourishment in this Portion",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfacePlum
                                )
                                Text(
                                    text = "Scaled for ${state.quantityGrams.toInt()}g serving",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariantMuted
                                )
                            }
                            Text(
                                text = "${scaled.energyKcal?.toInt() ?: "N/A"} kcal",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryTerracotta
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Essential Nutrients Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NutrientMiniStat("Protein", scaled.proteinG?.let { "${it}g" } ?: "N/A", NutrientProtein)
                            NutrientMiniStat("Carbs", scaled.carbohydrateG?.let { "${it}g" } ?: "N/A", NutrientCarbs)
                            NutrientMiniStat("Healthy Fat", scaled.fatG?.let { "${it}g" } ?: "N/A", NutrientFat)
                            NutrientMiniStat("Fibre", scaled.dietaryFibreG?.let { "${it}g" } ?: "N/A", NutrientFibre)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Micronutrients Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NutrientMiniStat("Calcium", scaled.calciumMg?.let { "${it}mg" } ?: "N/A", NutrientMinerals)
                            NutrientMiniStat("Iron", scaled.ironMg?.let { "${it}mg" } ?: "N/A", NutrientMinerals)
                            NutrientMiniStat("Sodium", scaled.sodiumMg?.let { "${it}mg" } ?: "N/A", NutrientMinerals)
                            NutrientMiniStat("Potassium", scaled.potassiumMg?.let { "${it}mg" } ?: "N/A", NutrientMinerals)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceWarm)
                                .padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = SecondarySage,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scaled from laboratory values: (nutrient per 100g × ${state.quantityGrams.toInt()}g) / 100",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(96.dp))
            }
        }
    }
}

@Composable
private fun NutrientMiniStat(name: String, value: String, accentColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceWarm)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariantMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
    }
}
