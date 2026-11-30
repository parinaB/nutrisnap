package com.nutrisnap.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.nutrisnap.data.local.entity.MealFoodItemEntity
import com.nutrisnap.data.local.entity.MealRecordEntity
import com.nutrisnap.data.local.entity.MealRecordWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface MealRecordDao {
    @Transaction
    @Query("SELECT * FROM meal_records WHERE date = :date ORDER BY timestamp ASC")
    fun getMealsWithItemsByDate(date: String): Flow<List<MealRecordWithItems>>

    @Transaction
    @Query("SELECT * FROM meal_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, timestamp ASC")
    fun getMealsBetweenDates(startDate: String, endDate: String): Flow<List<MealRecordWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealRecord(record: MealRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealFoodItems(items: List<MealFoodItemEntity>)

    @Query("DELETE FROM meal_records WHERE id = :id")
    suspend fun deleteMealRecord(id: Long)

    @Query("DELETE FROM meal_food_items WHERE id = :id")
    suspend fun deleteMealFoodItem(id: Long)
}
