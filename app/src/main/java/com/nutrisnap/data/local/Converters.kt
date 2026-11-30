package com.nutrisnap.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.BiologicalSex
import com.nutrisnap.domain.model.DietaryGoal
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.PhysicalActivityLevel
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.StandardMeasure

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromSex(value: BiologicalSex): String = value.name

    @TypeConverter
    fun toSex(value: String): BiologicalSex = BiologicalSex.valueOf(value)

    @TypeConverter
    fun fromActivityLevel(value: PhysicalActivityLevel): String = value.name

    @TypeConverter
    fun toActivityLevel(value: String): PhysicalActivityLevel = PhysicalActivityLevel.valueOf(value)

    @TypeConverter
    fun fromDietaryGoal(value: DietaryGoal): String = value.name

    @TypeConverter
    fun toDietaryGoal(value: String): DietaryGoal = DietaryGoal.valueOf(value)

    @TypeConverter
    fun fromDietaryPreference(value: DietaryPreference): String = value.name

    @TypeConverter
    fun toDietaryPreference(value: String): DietaryPreference = DietaryPreference.valueOf(value)

    @TypeConverter
    fun fromMealCategory(value: MealCategory): String = value.name

    @TypeConverter
    fun toMealCategory(value: String): MealCategory = MealCategory.valueOf(value)

    @TypeConverter
    fun fromPreparationState(value: PreparationState): String = value.name

    @TypeConverter
    fun toPreparationState(value: String): PreparationState = PreparationState.valueOf(value)

    @TypeConverter
    fun fromAllergenList(list: List<Allergen>): String {
        return gson.toJson(list.map { it.name })
    }

    @TypeConverter
    fun toAllergenList(value: String?): List<Allergen> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        val names: List<String> = gson.fromJson(value, type) ?: emptyList()
        return names.mapNotNull {
            try {
                Allergen.valueOf(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String = gson.toJson(list)

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromStandardMeasures(list: List<StandardMeasure>): String = gson.toJson(list)

    @TypeConverter
    fun toStandardMeasures(value: String?): List<StandardMeasure> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<StandardMeasure>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }
}
