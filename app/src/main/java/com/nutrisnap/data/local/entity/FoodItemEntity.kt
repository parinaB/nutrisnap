package com.nutrisnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.StandardMeasure

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val localName: String?,
    val sourceDatabase: String,
    val foodGroup: String,
    val preparationState: PreparationState,
    val referenceQuantity: Double,
    val measurementUnit: String,
    val energyKcal: Double?,
    val proteinG: Double?,
    val carbohydrateG: Double?,
    val fatG: Double?,
    val saturatedFatG: Double?,
    val dietaryFibreG: Double?,
    val totalSugarsG: Double?,
    val calciumMg: Double?,
    val ironMg: Double?,
    val sodiumMg: Double?,
    val potassiumMg: Double?,
    val dietaryPreference: DietaryPreference,
    val allergens: List<Allergen>,
    val standardMeasures: List<StandardMeasure>
) {
    fun toDomain(): FoodItem {
        return FoodItem(
            id = id,
            name = name,
            localName = localName,
            sourceDatabase = sourceDatabase,
            foodGroup = foodGroup,
            preparationState = preparationState,
            referenceQuantity = referenceQuantity,
            measurementUnit = measurementUnit,
            energyKcal = energyKcal,
            proteinG = proteinG,
            carbohydrateG = carbohydrateG,
            fatG = fatG,
            saturatedFatG = saturatedFatG,
            dietaryFibreG = dietaryFibreG,
            totalSugarsG = totalSugarsG,
            calciumMg = calciumMg,
            ironMg = ironMg,
            sodiumMg = sodiumMg,
            potassiumMg = potassiumMg,
            dietaryPreference = dietaryPreference,
            allergens = allergens,
            standardMeasures = standardMeasures
        )
    }

    companion object {
        fun fromDomain(domain: FoodItem): FoodItemEntity {
            return FoodItemEntity(
                id = domain.id,
                name = domain.name,
                localName = domain.localName,
                sourceDatabase = domain.sourceDatabase,
                foodGroup = domain.foodGroup,
                preparationState = domain.preparationState,
                referenceQuantity = domain.referenceQuantity,
                measurementUnit = domain.measurementUnit,
                energyKcal = domain.energyKcal,
                proteinG = domain.proteinG,
                carbohydrateG = domain.carbohydrateG,
                fatG = domain.fatG,
                saturatedFatG = domain.saturatedFatG,
                dietaryFibreG = domain.dietaryFibreG,
                totalSugarsG = domain.totalSugarsG,
                calciumMg = domain.calciumMg,
                ironMg = domain.ironMg,
                sodiumMg = domain.sodiumMg,
                potassiumMg = domain.potassiumMg,
                dietaryPreference = domain.dietaryPreference,
                allergens = domain.allergens,
                standardMeasures = domain.standardMeasures
            )
        }
    }
}
