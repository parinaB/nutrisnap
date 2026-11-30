package com.nutrisnap.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nutrisnap.data.local.dao.FoodItemDao
import com.nutrisnap.data.local.dao.MealRecordDao
import com.nutrisnap.data.local.dao.UserProfileDao
import com.nutrisnap.data.local.entity.FoodItemEntity
import com.nutrisnap.data.local.entity.MealFoodItemEntity
import com.nutrisnap.data.local.entity.MealRecordEntity
import com.nutrisnap.data.local.entity.UserProfileEntity
import com.nutrisnap.domain.model.FoodItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader

@Database(
    entities = [
        UserProfileEntity::class,
        FoodItemEntity::class,
        MealRecordEntity::class,
        MealFoodItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NutriSnapDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun mealRecordDao(): MealRecordDao

    companion object {
        const val DATABASE_NAME = "nutrisnap.db"

        fun buildDatabase(context: Context, applicationScope: CoroutineScope): NutriSnapDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                NutriSnapDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(DatabaseCallback(context, applicationScope))
                .fallbackToDestructiveMigration()
                .build()
        }

        private class DatabaseCallback(
            private val context: Context,
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Prepopulate database with verified IFCT 2017 dataset
                scope.launch(Dispatchers.IO) {
                    prepopulateDatabase(context)
                }
            }

            private suspend fun prepopulateDatabase(context: Context) {
                try {
                    val inputStream = context.assets.open("database/ifct_foods.json")
                    val reader = InputStreamReader(inputStream)
                    val type = object : TypeToken<List<FoodItem>>() {}.type
                    val foods: List<FoodItem> = Gson().fromJson(reader, type)
                    reader.close()

                    val entities = foods.map { FoodItemEntity.fromDomain(it) }
                    val database = buildDatabase(context, scope)
                    database.foodItemDao().insertFoods(entities)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
