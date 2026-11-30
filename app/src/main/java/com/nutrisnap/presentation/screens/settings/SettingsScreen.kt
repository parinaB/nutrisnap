package com.nutrisnap.presentation.screens.settings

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.ErrorContainerRose
import com.nutrisnap.presentation.theme.ErrorRose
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
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Preferences & Sources",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Update profile, targets, and external data sources",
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
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Button(
                        onClick = { viewModel.saveChanges(onSuccess = onNavigateBack) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryTerracotta,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save Profile Changes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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
            Spacer(modifier = Modifier.height(6.dp))

            // Edit Biometrics
            Text(
                text = "Edit Body Measurements",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.age,
                    onValueChange = { viewModel.updateAge(it) },
                    label = { Text("Age (yr)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWarm,
                        unfocusedContainerColor = SurfaceWarm,
                        focusedBorderColor = PrimaryTerracotta,
                        unfocusedBorderColor = OutlineSoft
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.heightCm,
                    onValueChange = { viewModel.updateHeight(it) },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWarm,
                        unfocusedContainerColor = SurfaceWarm,
                        focusedBorderColor = PrimaryTerracotta,
                        unfocusedBorderColor = OutlineSoft
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.weightKg,
                    onValueChange = { viewModel.updateWeight(it) },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWarm,
                        unfocusedContainerColor = SurfaceWarm,
                        focusedBorderColor = PrimaryTerracotta,
                        unfocusedBorderColor = OutlineSoft
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Activity Level
            Text(
                text = "How Active Are You?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhysicalActivityLevel.values().forEach { level ->
                    val isSelected = state.activityLevel == level
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updateActivity(level) },
                        label = {
                            Text(
                                level.displayName,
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

            Spacer(modifier = Modifier.height(20.dp))

            // Dietary Goal
            Text(
                text = "Your Health Goal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietaryGoal.values().forEach { goal ->
                    val isSelected = state.dietaryGoal == goal
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updateGoal(goal) },
                        label = {
                            Text(
                                goal.displayName,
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

            Spacer(modifier = Modifier.height(20.dp))

            // Dietary Preference
            Text(
                text = "Dietary Preference",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietaryPreference.values().forEach { pref ->
                    val isSelected = state.dietaryPreference == pref
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updatePreference(pref) },
                        label = {
                            Text(
                                pref.displayName,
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

            Spacer(modifier = Modifier.height(24.dp))

            // USDA API Configuration
            Text(
                text = "USDA FoodData Central API",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnBackgroundPlum
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Used for online fallback searches. Uses 'DEMO_KEY' by default (30 req/hr, 50 req/day). Replace with your free key from fdc.nal.usda.gov for higher limits.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariantMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.usdaApiKey,
                onValueChange = { viewModel.updateApiKey(it) },
                label = { Text("USDA FDC API Key") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedBorderColor = PrimaryTerracotta,
                    unfocusedBorderColor = OutlineSoft
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Verified Data Sources Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SecondarySageContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Storage,
                                contentDescription = null,
                                tint = SecondarySage,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Nutrition Database Provenance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "1. Indian Food Composition Tables (IFCT 2017)\n" +
                                "Published by National Institute of Nutrition (ICMR-NIN), Hyderabad.\n" +
                                "Verified per-100g compositions with authentic standard household measures.\n\n" +
                                "2. USDA FoodData Central (FDC)\n" +
                                "U.S. Department of Agriculture, Agricultural Research Service.\n" +
                                "Foundation and SR Legacy nutrient profiles with clear provenance attribution.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantMuted,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scientific Methodology Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PrimaryTerracottaContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = PrimaryTerracotta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Scientific Methodology & Calculations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfacePlum
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "• Resting Burn (BMR): Mifflin-St Jeor (1990) equation\n" +
                                "• Total Daily Energy (TDEE): BMR × Physical Activity Level (PAL)\n" +
                                "• Recommended Daily Allowances: ICMR-NIN 2020 RDA for Indians\n" +
                                "• Protein: 0.83g/kg base reference body weight\n" +
                                "• Dietary Fibre: 30g minimum per 2000 kcal\n" +
                                "• Portion Scaling: (Per-100g nutrient × consumed grams) / 100",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariantMuted,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Safety & Medical Disclaimer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorContainerRose.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = ErrorRose, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Medical & Educational Disclaimer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRose
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NutriSnap is an educational nutrition tracker and lifestyle planning application. It does not provide medical diagnoses, clinical dietetics, or therapeutic treatments for eating disorders, pregnancy, kidney disease, or diabetes. Always consult a certified physician or registered dietitian for clinical conditions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfacePlum,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}
