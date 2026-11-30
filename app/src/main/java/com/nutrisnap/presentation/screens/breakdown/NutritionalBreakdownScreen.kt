package com.nutrisnap.presentation.screens.breakdown

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.presentation.components.AttributionBadge
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.ErrorContainerRose
import com.nutrisnap.presentation.theme.ErrorRose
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
fun NutritionalBreakdownScreen(
    onNavigateBack: () -> Unit,
    viewModel: NutritionalBreakdownViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val food = state.foodItem

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Nutritional Profile",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Laboratory-tested nutrient profile",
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
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryTerracotta)
            }
        } else if (food != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Header Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                        if (!food.localName.isNullOrBlank()) {
                            Text(
                                text = food.localName,
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurfaceVariantMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AttributionBadge(sourceDatabase = food.sourceDatabase)
                            Text(
                                text = "Code: ${food.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariantMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Food Metadata Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Food Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailRow("Food Category", food.foodGroup)
                        DetailRow("Preparation State", food.preparationState.displayName)
                        DetailRow("Reference Quantity", "${food.referenceQuantity} ${food.measurementUnit}")
                        DetailRow("Dietary Classification", food.dietaryPreference.displayName)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Allergen Notices
                if (food.allergens.isNotEmpty()) {
                    Surface(
                        color = ErrorContainerRose.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = ErrorRose,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Allergen Advisory",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ErrorRose,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Contains: ${food.allergens.joinToString { it.displayName }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfacePlum
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Macronutrients Card
                Text(
                    text = "Essential Nutrients (per 100g)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Text(
                    text = "Core building blocks powering daily metabolism",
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
                    Column(modifier = Modifier.padding(18.dp)) {
                        NutrientRow("Energy / Calories", food.energyKcal?.let { "${it.toInt()} kcal" }, isBold = true, highlightColor = PrimaryTerracotta)
                        NutrientRow("Protein", food.proteinG?.let { "${it}g" }, highlightColor = NutrientProtein)
                        NutrientRow("Carbohydrates (Total)", food.carbohydrateG?.let { "${it}g" }, highlightColor = NutrientCarbs)
                        NutrientRow("Dietary Fibre", food.dietaryFibreG?.let { "${it}g" }, highlightColor = NutrientFibre)
                        NutrientRow("Total Sugars", food.totalSugarsG?.let { "${it}g" })
                        NutrientRow("Total Fat", food.fatG?.let { "${it}g" }, highlightColor = NutrientFat)
                        NutrientRow("Saturated Fat", food.saturatedFatG?.let { "${it}g" })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Micronutrients Card
                Text(
                    text = "Vital Minerals & Micronutrients (per 100g)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Text(
                    text = "Trace elements supporting cellular and physiological health",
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
                    Column(modifier = Modifier.padding(18.dp)) {
                        NutrientRow("Calcium (Ca)", food.calciumMg?.let { "${it}mg" }, highlightColor = NutrientMinerals)
                        NutrientRow("Iron (Fe)", food.ironMg?.let { "${it}mg" }, highlightColor = NutrientMinerals)
                        NutrientRow("Sodium (Na)", food.sodiumMg?.let { "${it}mg" }, highlightColor = NutrientMinerals)
                        NutrientRow("Potassium (K)", food.potassiumMg?.let { "${it}mg" }, highlightColor = NutrientMinerals)
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariantMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = OnSurfacePlum
        )
    }
    HorizontalDivider(color = OutlineSoft.copy(alpha = 0.5f))
}

@Composable
private fun NutrientRow(
    label: String,
    value: String?,
    isBold: Boolean = false,
    highlightColor: Color? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (isBold) (highlightColor ?: OnSurfacePlum) else OnSurfacePlum
        )
        Text(
            text = value ?: "Unavailable",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = if (value != null) (highlightColor ?: OnSurfacePlum) else OnSurfaceVariantMuted
        )
    }
    HorizontalDivider(color = OutlineSoft.copy(alpha = 0.5f))
}
