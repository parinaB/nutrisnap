package com.nutrisnap.presentation.screens.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.NutrientCarbs
import com.nutrisnap.presentation.theme.NutrientCarbsContainer
import com.nutrisnap.presentation.theme.NutrientFat
import com.nutrisnap.presentation.theme.NutrientFatContainer
import com.nutrisnap.presentation.theme.NutrientFibre
import com.nutrisnap.presentation.theme.NutrientFibreContainer
import com.nutrisnap.presentation.theme.NutrientMinerals
import com.nutrisnap.presentation.theme.NutrientProtein
import com.nutrisnap.presentation.theme.NutrientProteinContainer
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
fun DailyDashboardScreen(
    onNavigateBack: () -> Unit,
    viewModel: DailyDashboardViewModel = hiltViewModel()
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
                            text = "How You Fueled Today",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Daily nourishment balance",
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

            // Date Badge Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardPastelPeach,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Spa,
                        contentDescription = null,
                        tint = PrimaryTerracotta,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recorded Intake for ${state.selectedDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSurfacePlum
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            summary?.let { sum ->
                // Macro Energy Distribution Card
                val totalMacroCalories = (sum.consumedProtein * 4) + (sum.consumedCarbs * 4) + (sum.consumedFat * 9)
                val proteinPct = if (totalMacroCalories > 0) ((sum.consumedProtein * 4 / totalMacroCalories) * 100).toInt() else 0
                val carbsPct = if (totalMacroCalories > 0) ((sum.consumedCarbs * 4 / totalMacroCalories) * 100).toInt() else 0
                val fatPct = if (totalMacroCalories > 0) ((sum.consumedFat * 9 / totalMacroCalories) * 100).toInt() else 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Energy Distribution",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                        Text(
                            text = "Proportion of calories from major food groups",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Multi-segment ratio bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(SurfaceVariantWarm)
                        ) {
                            if (carbsPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(carbsPct.toFloat().coerceAtLeast(1f))
                                        .fillMaxSize()
                                        .background(NutrientCarbs)
                                )
                            }
                            if (proteinPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(proteinPct.toFloat().coerceAtLeast(1f))
                                        .fillMaxSize()
                                        .background(NutrientProtein)
                                )
                            }
                            if (fatPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(fatPct.toFloat().coerceAtLeast(1f))
                                        .fillMaxSize()
                                        .background(NutrientFat)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MacroStatPill(name = "Carbs", pct = carbsPct, target = "50-60%", color = NutrientCarbs)
                            MacroStatPill(name = "Protein", pct = proteinPct, target = "15-20%", color = NutrientProtein)
                            MacroStatPill(name = "Fats", pct = fatPct, target = "20-30%", color = NutrientFat)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Detailed Nutrient Progress Card
                Text(
                    text = "Essential Nutrients vs Recommended Target",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Text(
                    text = "Personalized targets derived from ICMR-NIN 2020 RDA",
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
                        NutrientProgressRow("Daily Energy", sum.consumedCalories, sum.target.targetCalories.toDouble(), "kcal", PrimaryTerracotta, "Fuel for daily activities")
                        NutrientProgressRow("Protein", sum.consumedProtein, sum.target.targetProteinG, "g", NutrientProtein, "Builds & repairs muscle")
                        NutrientProgressRow("Carbohydrates", sum.consumedCarbs, sum.target.targetCarbsG, "g", NutrientCarbs, "Steady daily energy")
                        NutrientProgressRow("Healthy Fats", sum.consumedFat, sum.target.targetFatG, "g", NutrientFat, "Brain & hormone health")
                        NutrientProgressRow("Dietary Fibre", sum.consumedFibre, sum.target.targetFibreG, "g", NutrientFibre, "Smooth digestion & gut health")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Micronutrients Status Card
                Text(
                    text = "Vital Minerals & Electrolytes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundPlum
                )
                Text(
                    text = "Key micronutrients supporting immunity and bone health",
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
                        MicroNutrientStatusRow("Calcium", sum.consumedCalcium, sum.target.targetCalciumMg, "mg", isUpperLimit = false, benefit = "Strong bones & teeth")
                        MicroNutrientStatusRow("Iron", sum.consumedIron, sum.target.targetIronMg, "mg", isUpperLimit = false, benefit = "Oxygen transport & vitality")
                        MicroNutrientStatusRow("Sodium", sum.consumedSodium, sum.target.targetSodiumMg, "mg", isUpperLimit = true, benefit = "Fluid & nerve balance")
                        MicroNutrientStatusRow("Potassium", sum.consumedPotassium, sum.target.targetPotassiumMg, "mg", isUpperLimit = false, benefit = "Heart rhythm & muscles")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Gentle Guidance Note
                Surface(
                    color = CardPastelVanilla,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(SecondarySageContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = SecondarySage,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Reference Methodology",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfacePlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Based on ICMR-NIN 2020 RDA. Values reflect logged meals against standard biological benchmarks for educational awareness. This does not constitute clinical medical advice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariantMuted,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun MacroStatPill(name: String, pct: Int, target: String, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$name: $pct%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurfacePlum
            )
        }
        Text(
            text = "Target: $target",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariantMuted
        )
    }
}

@Composable
private fun NutrientProgressRow(
    label: String,
    consumed: Double,
    target: Double,
    unit: String,
    color: Color,
    description: String
) {
    val progress = if (target > 0) (consumed / target).toFloat().coerceIn(0f, 1f) else 0f

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfacePlum
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantMuted
                )
            }
            Text(
                text = "${String.format("%.1f", consumed)} / ${String.format("%.1f", target)} $unit",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = OnSurfacePlum
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = SurfaceVariantWarm,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun MicroNutrientStatusRow(
    label: String,
    consumed: Double,
    target: Double,
    unit: String,
    isUpperLimit: Boolean,
    benefit: String
) {
    val isAdequate = if (isUpperLimit) consumed <= target else consumed >= target * 0.75

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurfacePlum
            )
            Text(
                text = "$benefit • ${String.format("%.1f", consumed)} of ${String.format("%.1f", target)} $unit",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariantMuted
            )
        }

        Surface(
            color = if (isAdequate) CardPastelSage else CardPastelPeach,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isAdequate) SecondarySage else PrimaryTerracotta)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isAdequate) "On Track" else "Needs a Boost",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isAdequate) SecondarySage else PrimaryTerracotta
                )
            }
        }
    }
}
