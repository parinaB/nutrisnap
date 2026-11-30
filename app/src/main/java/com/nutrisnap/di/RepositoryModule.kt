package com.nutrisnap.di

import com.nutrisnap.data.repository.FoodRepositoryImpl
import com.nutrisnap.data.repository.MealRepositoryImpl
import com.nutrisnap.data.repository.UserProfileRepositoryImpl
import com.nutrisnap.domain.repository.FoodRepository
import com.nutrisnap.domain.repository.MealRepository
import com.nutrisnap.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFoodRepository(impl: FoodRepositoryImpl): FoodRepository

    @Binds
    @Singleton
    abstract fun bindMealRepository(impl: MealRepositoryImpl): MealRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(impl: UserProfileRepositoryImpl): UserProfileRepository
}
