package com.nutrisnap.presentation.screens.search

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.presentation.components.FoodItemCard
import com.nutrisnap.presentation.theme.BackgroundCream
import com.nutrisnap.presentation.theme.CardPastelPeach
import com.nutrisnap.presentation.theme.CardPastelVanilla
import com.nutrisnap.presentation.theme.ErrorContainerRose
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
fun FoodSearchScreen(
    onNavigateBack: () -> Unit,
    onFoodSelected: (String) -> Unit,
    viewModel: FoodSearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val queryText by viewModel.query.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Cereals", "Pulses", "Vegetables", "Fruits", "Dairy", "Nuts", "Eggs", "Meat")

    Scaffold(
        containerColor = BackgroundCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Find Foods (${state.mealCategory.displayName})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Text(
                            text = "Search verified Indian & USDA foods",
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryTerracotta,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom Food")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Search Input Field
            OutlinedTextField(
                value = queryText,
                onValueChange = { viewModel.onQueryChange(it) },
                label = { Text("Search dishes, fruits, dal, roti...", color = OnSurfaceVariantMuted) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = PrimaryTerracotta
                    )
                },
                trailingIcon = {
                    if (queryText.isNotBlank()) {
                        IconButton(
                            onClick = { viewModel.searchRemoteUsda() },
                            enabled = !state.isSearchingRemote
                        ) {
                            if (state.isSearchingRemote) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = PrimaryTerracotta
                                )
                            } else {
                                Icon(
                                    Icons.Default.CloudDownload,
                                    contentDescription = "Search USDA Online",
                                    tint = PrimaryTerracotta
                                )
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedBorderColor = PrimaryTerracotta,
                    unfocusedBorderColor = OutlineSoft
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (queryText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Searching verified IFCT database",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariantMuted
                    )
                    TextButton(onClick = { viewModel.searchRemoteUsda() }) {
                        Text(
                            text = "Search USDA Online →",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryTerracotta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = state.categoryFilter == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onCategoryFilterChange(cat) },
                        label = {
                            Text(
                                cat,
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

            state.remoteErrorMessage?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = ErrorContainerRose.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfacePlum,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Results List
            if (state.searchResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CardPastelPeach),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = PrimaryTerracotta,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No matching foods found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundPlum
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try searching online via USDA or create your own custom recipe dish.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariantMuted
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryTerracotta)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Custom Food", color = PrimaryTerracotta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.searchResults, key = { it.id }) { food ->
                        FoodItemCard(
                            food = food,
                            onClick = { onFoodSelected(food.id) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CustomFoodDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, cal, pro, carb, fat, fib, cat, pref ->
                viewModel.addCustomFood(name, cal, pro, carb, fat, fib, cat, pref) { newId ->
                    showAddDialog = false
                    onFoodSelected(newId)
                }
            }
        )
    }
}

@Composable
private fun CustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double?, Double?, Double?, Double?, Double?, String, DietaryPreference) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fibre by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Custom Dish") }
    var preference by remember { mutableStateOf(DietaryPreference.VEGETARIAN) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWarm,
        title = {
            Text(
                text = "Add Custom Food (per 100g)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurfacePlum
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name *") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Daily Energy (kcal) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbohydrates (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Healthy Fats (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fibre,
                    onValueChange = { fibre = it },
                    label = { Text("Dietary Fibre (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && calories.toDoubleOrNull() != null) {
                        onSave(
                            name,
                            calories.toDoubleOrNull(),
                            protein.toDoubleOrNull(),
                            carbs.toDoubleOrNull(),
                            fat.toDoubleOrNull(),
                            fibre.toDoubleOrNull(),
                            category,
                            preference
                        )
                    }
                },
                enabled = name.isNotBlank() && calories.toDoubleOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Save & Select", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OnSurfaceVariantMuted)
            }
        }
    )
}
