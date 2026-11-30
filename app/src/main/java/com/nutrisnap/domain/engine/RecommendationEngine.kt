package com.nutrisnap.domain.engine

import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.Recommendation
import com.nutrisnap.domain.model.UserProfile

object RecommendationEngine {

    /**
     * Generates traceable, explainable food recommendations based on the user's
     * profile, verified database foods, and actual logged nutritional gaps.
     */
    fun generateRecommendations(
        profile: UserProfile,
        summary: DailyNutritionSummary,
        availableFoods: List<FoodItem>
    ): List<Recommendation> {
        // 1. Filter out all foods that violate hard allergen restrictions or dietary preferences
        val safeFoods = AllergyFilter.filterSafeFoods(availableFoods, profile)
        if (safeFoods.isEmpty()) return emptyList()

        val recommendations = mutableListOf<Recommendation>()
        val target = summary.target

        // 2. Analyze Protein Shortfall (consumed < 85% of target)
        if (summary.consumedProtein < target.targetProteinG * 0.85) {
            val deficit = target.targetProteinG - summary.consumedProtein
            val proteinRichFoods = safeFoods
                .filter { (it.proteinG ?: 0.0) >= 12.0 }
                .sortedByDescending { it.proteinG ?: 0.0 }
                .take(3)

            for (food in proteinRichFoods) {
                val proteinPer100 = food.proteinG ?: 0.0
                recommendations.add(
                    Recommendation(
                        id = "rec_protein_${food.id}",
                        title = "Boost Your Protein Intake",
                        foodItem = food,
                        servingSuggestion = food.standardMeasures.firstOrNull()?.name ?: "100g portion",
                        targetNutrient = "Protein",
                        rationale = "Your logged protein intake (${String.format("%.1f", summary.consumedProtein)}g) " +
                                "is currently below your daily target (${String.format("%.1f", target.targetProteinG)}g). " +
                                "${food.name} provides ${String.format("%.1f", proteinPer100)}g of protein per 100g and fits your ${profile.dietaryPreference.displayName} preference.",
                        nutrientValuePerPortion = proteinPer100,
                        nutrientUnit = "g",
                        priority = 1
                    )
                )
            }
        }

        // 3. Analyze Dietary Fibre Shortfall (consumed < 75% of target)
        if (summary.consumedFibre < target.targetFibreG * 0.75) {
            val deficit = target.targetFibreG - summary.consumedFibre
            val fibreRichFoods = safeFoods
                .filter { (it.dietaryFibreG ?: 0.0) >= 4.0 }
                .sortedByDescending { it.dietaryFibreG ?: 0.0 }
                .take(3)

            for (food in fibreRichFoods) {
                val fibrePer100 = food.dietaryFibreG ?: 0.0
                recommendations.add(
                    Recommendation(
                        id = "rec_fibre_${food.id}",
                        title = "Increase Dietary Fibre",
                        foodItem = food,
                        servingSuggestion = food.standardMeasures.firstOrNull()?.name ?: "100g portion",
                        targetNutrient = "Dietary Fibre",
                        rationale = "Your logged fibre intake (${String.format("%.1f", summary.consumedFibre)}g) " +
                                "is below the ICMR-NIN recommended target (${String.format("%.1f", target.targetFibreG)}g). " +
                                "${food.name} delivers ${String.format("%.1f", fibrePer100)}g fibre per 100g to support digestive health.",
                        nutrientValuePerPortion = fibrePer100,
                        nutrientUnit = "g",
                        priority = 1
                    )
                )
            }
        }

        // 4. Analyze Iron Shortfall (consumed < 70% of target)
        if (summary.consumedIron < target.targetIronMg * 0.70) {
            val ironRichFoods = safeFoods
                .filter { (it.ironMg ?: 0.0) >= 2.5 }
                .sortedByDescending { it.ironMg ?: 0.0 }
                .take(2)

            for (food in ironRichFoods) {
                val ironPer100 = food.ironMg ?: 0.0
                recommendations.add(
                    Recommendation(
                        id = "rec_iron_${food.id}",
                        title = "Iron-Rich Food Suggestion",
                        foodItem = food,
                        servingSuggestion = food.standardMeasures.firstOrNull()?.name ?: "100g portion",
                        targetNutrient = "Iron",
                        rationale = "Your logged iron intake (${String.format("%.1f", summary.consumedIron)}mg) " +
                                "appears lower than your daily target (${String.format("%.1f", target.targetIronMg)}mg). " +
                                "${food.name} provides ${String.format("%.1f", ironPer100)}mg iron per 100g.",
                        nutrientValuePerPortion = ironPer100,
                        nutrientUnit = "mg",
                        priority = 2
                    )
                )
            }
        }

        // 5. Analyze Calcium Shortfall (consumed < 70% of target)
        if (summary.consumedCalcium < target.targetCalciumMg * 0.70) {
            val calciumRichFoods = safeFoods
                .filter { (it.calciumMg ?: 0.0) >= 120.0 }
                .sortedByDescending { it.calciumMg ?: 0.0 }
                .take(2)

            for (food in calciumRichFoods) {
                val calciumPer100 = food.calciumMg ?: 0.0
                recommendations.add(
                    Recommendation(
                        id = "rec_calcium_${food.id}",
                        title = "Calcium-Rich Food Suggestion",
                        foodItem = food,
                        servingSuggestion = food.standardMeasures.firstOrNull()?.name ?: "100g portion",
                        targetNutrient = "Calcium",
                        rationale = "Your logged calcium intake (${String.format("%.1f", summary.consumedCalcium)}mg) " +
                                "is below your target (${String.format("%.1f", target.targetCalciumMg)}mg). " +
                                "${food.name} supplies ${String.format("%.1f", calciumPer100)}mg calcium per 100g for bone health.",
                        nutrientValuePerPortion = calciumPer100,
                        nutrientUnit = "mg",
                        priority = 2
                    )
                )
            }
        }

        // 6. If no specific shortfalls detected, provide general balance recommendations
        if (recommendations.isEmpty()) {
            val balancedFoods = safeFoods
                .filter { (it.energyKcal ?: 0.0) in 80.0..300.0 && (it.dietaryFibreG ?: 0.0) >= 2.0 }
                .shuffled()
                .take(3)

            for (food in balancedFoods) {
                recommendations.add(
                    Recommendation(
                        id = "rec_balance_${food.id}",
                        title = "Nutrient-Dense Option",
                        foodItem = food,
                        servingSuggestion = food.standardMeasures.firstOrNull()?.name ?: "100g portion",
                        targetNutrient = "General Balance",
                        rationale = "You are tracking well towards your daily goals! ${food.name} offers wholesome nutritional density fitting your preferences.",
                        nutrientValuePerPortion = food.energyKcal ?: 0.0,
                        nutrientUnit = "kcal",
                        priority = 3
                    )
                )
            }
        }

        return recommendations.sortedBy { it.priority }
    }
}
