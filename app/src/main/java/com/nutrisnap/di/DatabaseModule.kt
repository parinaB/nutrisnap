package com.nutrisnap.di

import android.content.Context
import com.nutrisnap.data.local.NutriSnapDatabase
import com.nutrisnap.data.local.dao.FoodItemDao
import com.nutrisnap.data.local.dao.MealRecordDao
import com.nutrisnap.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        scope: CoroutineScope
    ): NutriSnapDatabase {
        return NutriSnapDatabase.buildDatabase(context, scope)
    }

    @Provides
    fun provideUserProfileDao(db: NutriSnapDatabase): UserProfileDao = db.userProfileDao()

    @Provides
    fun provideFoodItemDao(db: NutriSnapDatabase): FoodItemDao = db.foodItemDao()

    @Provides
    fun provideMealRecordDao(db: NutriSnapDatabase): MealRecordDao = db.mealRecordDao()
}
