package com.nutrisnap.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.nutrisnap.domain.model.Allergen
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.MealCategory
import com.nutrisnap.domain.model.MealFoodItem
import com.nutrisnap.domain.model.MealRecord

@Entity(
    tableName = "meal_records",
    indices = [Index(value = ["date"])]
)
data class MealRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mealCategory: MealCategory,
    val date: String, // "YYYY-MM-DD"
    val timestamp: Long
)

@Entity(
    tableName = "meal_food_items",
    foreignKeys = [
        ForeignKey(
            entity = MealRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["mealRecordId"])]
)
data class MealFoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mealRecordId: Long,
    val foodItemId: String,
    val foodName: String,
    val localName: String?,
    val sourceDatabase: String,
    val quantityGrams: Double,
    val measureName: String,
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
    val allergens: List<Allergen>
) {
    fun toDomain(): MealFoodItem {
        return MealFoodItem(
            id = id,
            mealRecordId = mealRecordId,
            foodItemId = foodItemId,
            foodName = foodName,
            localName = localName,
            sourceDatabase = sourceDatabase,
            quantityGrams = quantityGrams,
            measureName = measureName,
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
            allergens = allergens
        )
    }

    companion object {
        fun fromDomain(domain: MealFoodItem, parentId: Long): MealFoodItemEntity {
            return MealFoodItemEntity(
                id = domain.id,
                mealRecordId = parentId,
                foodItemId = domain.foodItemId,
                foodName = domain.foodName,
                localName = domain.localName,
                sourceDatabase = domain.sourceDatabase,
                quantityGrams = domain.quantityGrams,
                measureName = domain.measureName,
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
                allergens = domain.allergens
            )
        }
    }
}

data class MealRecordWithItems(
    @Embedded val mealRecord: MealRecordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "mealRecordId"
    )
    val items: List<MealFoodItemEntity>
) {
    fun toDomain(): MealRecord {
        return MealRecord(
            id = mealRecord.id,
            mealCategory = mealRecord.mealCategory,
            date = mealRecord.date,
            timestamp = mealRecord.timestamp,
            items = items.map { it.toDomain() }
        )
    }
}
