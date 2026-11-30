package com.nutrisnap.domain.repository

import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun getUserProfile(): Flow<UserProfile?>
    suspend fun saveUserProfile(profile: UserProfile)
    fun hasCompletedOnboarding(): Flow<Boolean>
    fun getNutritionTarget(): Flow<NutritionTarget?>
}
