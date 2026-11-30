package com.nutrisnap.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.PreparationState
import com.nutrisnap.domain.model.StandardMeasure

data class UsdaSearchResponse(
    @SerializedName("totalHits") val totalHits: Int,
    @SerializedName("currentPage") val currentPage: Int,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("foods") val foods: List<UsdaFoodItemDto> = emptyList()
)

data class UsdaFoodItemDto(
    @SerializedName("fdcId") val fdcId: Long,
    @SerializedName("description") val description: String,
    @SerializedName("dataType") val dataType: String?,
    @SerializedName("foodCategory") val foodCategory: String?,
    @SerializedName("servingSize") val servingSize: Double?,
    @SerializedName("servingSizeUnit") val servingSizeUnit: String?,
    @SerializedName("foodNutrients") val foodNutrients: List<UsdaFoodNutrientDto> = emptyList()
) {
    fun toDomain(): FoodItem {
        // USDA Nutrient IDs:
        // 1008: Energy (kcal)
        // 1003: Protein (g)
        // 1005: Carbohydrate, by difference (g)
        // 1004: Total lipid (fat) (g)
        // 1258: Fatty acids, total saturated (g)
        // 1079: Fiber, total dietary (g)
        // 2000: Sugars, total including NLEA (g)
        // 1087: Calcium, Ca (mg)
        // 1089: Iron, Fe (mg)
        // 1093: Sodium, Na (mg)
        // 1092: Potassium, K (mg)

        val nutrientMap = foodNutrients.associateBy { it.nutrientId }

        val energy = nutrientMap[1008]?.value
        val protein = nutrientMap[1003]?.value
        val carbs = nutrientMap[1005]?.value
        val fat = nutrientMap[1004]?.value
        val satFat = nutrientMap[1258]?.value
        val fibre = nutrientMap[1079]?.value
        val sugars = nutrientMap[2000]?.value ?: nutrientMap[1063]?.value
        val calcium = nutrientMap[1087]?.value
        val iron = nutrientMap[1089]?.value
        val sodium = nutrientMap[1093]?.value
        val potassium = nutrientMap[1092]?.value

        val measures = mutableListOf<StandardMeasure>()
        if (servingSize != null && servingSize > 0) {
            val unit = servingSizeUnit ?: "g"
            measures.add(StandardMeasure("1 serving ($servingSize $unit)", servingSize))
        }
        measures.add(StandardMeasure("100g reference", 100.0))

        return FoodItem(
            id = "USDA_$fdcId",
            name = description,
            localName = null,
            sourceDatabase = "USDA FoodData Central (FDC ID: $fdcId)",
            foodGroup = foodCategory ?: "General Food",
            preparationState = PreparationState.OTHER,
            referenceQuantity = 100.0,
            measurementUnit = "g",
            energyKcal = energy,
            proteinG = protein,
            carbohydrateG = carbs,
            fatG = fat,
            saturatedFatG = satFat,
            dietaryFibreG = fibre,
            totalSugarsG = sugars,
            calciumMg = calcium,
            ironMg = iron,
            sodiumMg = sodium,
            potassiumMg = potassium,
            dietaryPreference = DietaryPreference.VEGETARIAN, // default, user can adjust
            allergens = emptyList(),
            standardMeasures = measures
        )
    }
}

data class UsdaFoodNutrientDto(
    @SerializedName("nutrientId") val nutrientId: Int,
    @SerializedName("nutrientName") val nutrientName: String?,
    @SerializedName("nutrientNumber") val nutrientNumber: String?,
    @SerializedName("unitName") val unitName: String?,
    @SerializedName("value") val value: Double?
)
