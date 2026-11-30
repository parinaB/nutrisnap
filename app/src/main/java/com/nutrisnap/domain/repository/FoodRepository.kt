package com.nutrisnap.domain.repository

import com.nutrisnap.domain.model.FoodItem
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun getAllFoods(): Flow<List<FoodItem>>
    fun searchFoods(query: String): Flow<List<FoodItem>>
    fun getFoodById(id: String): Flow<FoodItem?>
    suspend fun insertFood(food: FoodItem): Long
    suspend fun searchRemoteUsdaFoods(query: String): Result<List<FoodItem>>
}
