package com.nutrisnap.presentation.screens.onboarding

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WavingHand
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelSage
import com.nutrisnap.presentation.theme.OnBackgroundPlum
import com.nutrisnap.presentation.theme.PrimaryTerracotta
import com.nutrisnap.presentation.theme.PrimaryTerracottaContainer
import com.nutrisnap.presentation.theme.SecondarySage
import com.nutrisnap.presentation.theme.SecondarySageContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Step ${state.currentStep} of 4",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundPlum
                    )
                },
                navigationIcon = {
                    if (state.currentStep > 1) {
                        IconButton(onClick = { viewModel.previousStep() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = OnBackgroundPlum)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundCream)
            )
        },
        bottomBar = {
            Surface(
                color = BackgroundCream,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (state.currentStep > 1) {
                        OutlinedButton(
                            onClick = { viewModel.previousStep() },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                    }

                    Button(
                        onClick = {
                            if (state.currentStep < 4) {
                                viewModel.nextStep()
                            } else {
                                viewModel.saveProfile(onSuccess = onOnboardingComplete)
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta),
                        modifier = Modifier.weight(1f),
                        enabled = !state.isSaving
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (state.currentStep == 4) "Start My Journey" else "Continue",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LinearProgressIndicator(
                progress = { state.currentStep / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = PrimaryTerracotta,
                trackColor = PrimaryTerracottaContainer.copy(alpha = 0.5f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(24.dp))

            when (state.currentStep) {
                1 -> Step1Biometrics(state, viewModel)
                2 -> Step2Activity(state, viewModel)
                3 -> Step3GoalsAndPreferences(state, viewModel)
                4 -> Step4AllergiesAndReview(state, viewModel)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Step1Biometrics(state: OnboardingUiState, viewModel: OnboardingViewModel) {
    Text(
        text = "Let's Get to Know You",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = OnBackgroundPlum
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Your biological sex and measurements help us accurately calculate your body's natural daily energy burn and nutritional targets.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 22.sp
    )

    Spacer(modifier = Modifier.height(24.dp))

    Text("Biological Sex", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BiologicalSex.values().forEach { sex ->
            val isSelected = state.sex == sex
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.updateSex(sex) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) PrimaryTerracottaContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sex.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) PrimaryTerracotta else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    OutlinedTextField(
        value = state.age,
        onValueChange = { viewModel.updateAge(it) },
        label = { Text("Age (years)") },
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(14.dp))

    OutlinedTextField(
        value = state.heightCm,
        onValueChange = { viewModel.updateHeight(it) },
        label = { Text("Height (cm)") },
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(14.dp))

    OutlinedTextField(
        value = state.weightKg,
        onValueChange = { viewModel.updateWeight(it) },
        label = { Text("Weight (kg)") },
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Step2Activity(state: OnboardingUiState, viewModel: OnboardingViewModel) {
    Text(
        text = "How Active Are You?",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = OnBackgroundPlum
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Your daily movement shapes how much energy your body needs each day. Pick the tier that best matches your routine.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 22.sp
    )

    Spacer(modifier = Modifier.height(20.dp))

    PhysicalActivityLevel.values().forEach { level ->
        val isSelected = state.activityLevel == level
        val friendlyTitle = when (level) {
            PhysicalActivityLevel.SEDENTARY -> "Mostly Sitting / Desk Routine"
            PhysicalActivityLevel.LIGHTLY_ACTIVE -> "Light Daily Walks / Light Movement"
            PhysicalActivityLevel.MODERATELY_ACTIVE -> "Active Lifestyle / Regular Workouts"
            PhysicalActivityLevel.VERY_ACTIVE -> "Intense Sports or Physical Labor"
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable { viewModel.updateActivityLevel(level) },
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) PrimaryTerracottaContainer else MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = friendlyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) PrimaryTerracotta else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = level.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Step3GoalsAndPreferences(state: OnboardingUiState, viewModel: OnboardingViewModel) {
    Text(
        text = "Your Goal & Diet Style",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = OnBackgroundPlum
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Whether you want to feel more energized, tone up, or maintain a healthy balance, we'll customize your daily targets.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(20.dp))

    Text("What is your goal?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))

    DietaryGoal.values().forEach { goal ->
        val isSelected = state.dietaryGoal == goal
        val friendlyGoalTitle = when (goal) {
            DietaryGoal.WEIGHT_LOSS -> "Gentle Weight Loss"
            DietaryGoal.WEIGHT_MAINTENANCE -> "Maintain Weight & Boost Vitality"
            DietaryGoal.WEIGHT_GAIN -> "Healthy Strength & Weight Gain"
            DietaryGoal.GENERAL_HEALTH -> "Everyday Nutritional Balance"
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .clickable { viewModel.updateDietaryGoal(goal) },
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) PrimaryTerracottaContainer else MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = friendlyGoalTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) PrimaryTerracotta else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text("Dietary Preference", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DietaryPreference.values().forEach { pref ->
            val isSelected = state.dietaryPreference == pref
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.updateDietaryPreference(pref) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) PrimaryTerracottaContainer else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pref.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) PrimaryTerracotta else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step4AllergiesAndReview(state: OnboardingUiState, viewModel: OnboardingViewModel) {
    Text(
        text = "Foods You Avoid",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = OnBackgroundPlum
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Your safety is our priority. We strictly filter out any ingredients you cannot eat or prefer to avoid.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(20.dp))

    Text("Select Any Allergies (Strictly Excluded)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Allergen.values().forEach { allergen ->
            val isSelected = state.selectedAllergies.contains(allergen)
            FilterChip(
                selected = isSelected,
                onClick = { viewModel.toggleAllergen(allergen) },
                label = { Text(allergen.displayName, style = MaterialTheme.typography.bodySmall) },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryTerracottaContainer,
                    selectedLabelColor = PrimaryTerracotta
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = state.intolerancesInput,
        onValueChange = { viewModel.updateIntolerances(it) },
        label = { Text("Sensitivities or Intolerances (e.g. Lactose)") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = state.dislikesInput,
        onValueChange = { viewModel.updateDislikes(it) },
        label = { Text("Foods you dislike (e.g. Bitter gourd, Mushrooms)") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Friendly Targets Summary Card
    state.calculatedTarget?.let { target ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardPastelPeach),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Spa, contentDescription = null, tint = PrimaryTerracotta, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Your Personalized Daily Needs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTerracotta
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "• Daily Energy Target: ${target.targetCalories} kcal",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "• Protein: about ${String.format("%.1f", target.targetProteinG)}g (builds and repairs muscles)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Carbs: ${String.format("%.1f", target.targetCarbsG)}g (steady energy throughout the day)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Healthy Fats: ${String.format("%.1f", target.targetFatG)}g (brain and hormone health)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Daily Fibre: ${target.targetFibreG.toInt()}g (smooth gut digestion)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Calculated in accordance with Indian Council of Medical Research (ICMR-NIN) 2020 RDA guidelines.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
