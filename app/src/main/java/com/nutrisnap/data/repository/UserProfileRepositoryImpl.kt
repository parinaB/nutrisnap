package com.nutrisnap.data.repository

import com.nutrisnap.data.local.dao.UserProfileDao
import com.nutrisnap.data.local.entity.UserProfileEntity
import com.nutrisnap.domain.calculator.NutritionCalculator
import com.nutrisnap.domain.model.NutritionTarget
import com.nutrisnap.domain.model.UserProfile
import com.nutrisnap.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao
) : UserProfileRepository {

    override fun getUserProfile(): Flow<UserProfile?> {
        return userProfileDao.getUserProfile().map { it?.toDomain() }
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(UserProfileEntity.fromDomain(profile))
    }

    override fun hasCompletedOnboarding(): Flow<Boolean> {
        return userProfileDao.getProfileCount().map { it > 0 }
    }

    override fun getNutritionTarget(): Flow<NutritionTarget?> {
        return getUserProfile().map { profile ->
            profile?.let { NutritionCalculator.calculateDailyTargets(it) }
        }
    }
}
