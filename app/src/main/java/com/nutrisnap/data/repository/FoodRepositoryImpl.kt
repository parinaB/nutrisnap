package com.nutrisnap.data.repository

import com.nutrisnap.data.local.dao.FoodItemDao
import com.nutrisnap.data.local.entity.FoodItemEntity
import com.nutrisnap.data.remote.UsdaFdcApiService
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodRepositoryImpl @Inject constructor(
    private val foodItemDao: FoodItemDao,
    private val usdaApiService: UsdaFdcApiService
) : FoodRepository {

    override fun getAllFoods(): Flow<List<FoodItem>> {
        return foodItemDao.getAllFoods().map { list -> list.map { it.toDomain() } }
    }

    override fun searchFoods(query: String): Flow<List<FoodItem>> {
        return foodItemDao.searchFoods(query).map { list -> list.map { it.toDomain() } }
    }

    override fun getFoodById(id: String): Flow<FoodItem?> {
        return foodItemDao.getFoodById(id).map { it?.toDomain() }
    }

    override suspend fun insertFood(food: FoodItem): Long {
        return foodItemDao.insertFood(FoodItemEntity.fromDomain(food))
    }

    override suspend fun searchRemoteUsdaFoods(query: String): Result<List<FoodItem>> {
        return try {
            val response = usdaApiService.searchFoods(query = query)
            val domainFoods = response.foods.map { it.toDomain() }
            // Cache in room for fast future lookups
            val entities = domainFoods.map { FoodItemEntity.fromDomain(it) }
            foodItemDao.insertFoods(entities)
            Result.success(domainFoods)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
