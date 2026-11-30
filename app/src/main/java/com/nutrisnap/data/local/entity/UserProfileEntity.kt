package com.nutrisnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.UserProfile

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Long = 1L,
    val age: Int,
    val sex: BiologicalSex,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: PhysicalActivityLevel,
    val dietaryGoal: DietaryGoal,
    val dietaryPreference: DietaryPreference,
    val allergies: List<Allergen>,
    val intolerances: List<String>,
    val dislikes: List<String>,
    val hasMedicalCondition: Boolean,
    val medicalNotes: String?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): UserProfile {
        return UserProfile(
            id = id,
            age = age,
            sex = sex,
            heightCm = heightCm,
            weightKg = weightKg,
            activityLevel = activityLevel,
            dietaryGoal = dietaryGoal,
            dietaryPreference = dietaryPreference,
            allergies = allergies,
            intolerances = intolerances,
            dislikes = dislikes,
            hasMedicalCondition = hasMedicalCondition,
            medicalNotes = medicalNotes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(domain: UserProfile): UserProfileEntity {
            return UserProfileEntity(
                id = domain.id,
                age = domain.age,
                sex = domain.sex,
                heightCm = domain.heightCm,
                weightKg = domain.weightKg,
                activityLevel = domain.activityLevel,
                dietaryGoal = domain.dietaryGoal,
                dietaryPreference = domain.dietaryPreference,
                allergies = domain.allergies,
                intolerances = domain.intolerances,
                dislikes = domain.dislikes,
                hasMedicalCondition = domain.hasMedicalCondition,
                medicalNotes = domain.medicalNotes,
                createdAt = domain.createdAt,
                updatedAt = domain.updatedAt
            )
        }
    }
}
