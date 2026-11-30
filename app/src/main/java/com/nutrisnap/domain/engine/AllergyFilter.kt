package com.nutrisnap.domain.engine

import com.nutrisnap.domain.model.DietaryPreference
import com.nutrisnap.domain.model.FoodItem
import com.nutrisnap.domain.model.UserProfile

object AllergyFilter {

    /**
     * Determines whether a FoodItem is safe and permissible for the user's profile.
     * Enforces STRICT zero-tolerance hard allergen restrictions and dietary preferences.
     */
    fun isSafeForUser(food: FoodItem, profile: UserProfile): Boolean {
        // 1. HARD ALLERGEN RESTRICTION: Zero tolerance
        // If the food contains ANY allergen that the user is allergic to, it must be excluded.
        for (allergen in profile.allergies) {
            if (food.allergens.contains(allergen)) {
                return false
            }
        }

        // 2. DIETARY PREFERENCE RESTRICTION:
        when (profile.dietaryPreference) {
            DietaryPreference.VEGAN -> {
                // Must not be non-vegetarian, eggetarian, or contain dairy/eggs
                if (food.dietaryPreference == DietaryPreference.NON_VEGETARIAN ||
                    food.dietaryPreference == DietaryPreference.EGGETARIAN
                ) {
                    return false
                }
                if (food.allergens.contains(com.nutrisnap.domain.model.Allergen.DAIRY) ||
                    food.allergens.contains(com.nutrisnap.domain.model.Allergen.EGGS)
                ) {
                    return false
                }
            }
            DietaryPreference.VEGETARIAN -> {
                // Must not be non-vegetarian or eggetarian, and cannot contain meat/fish/egg
                if (food.dietaryPreference == DietaryPreference.NON_VEGETARIAN ||
                    food.dietaryPreference == DietaryPreference.EGGETARIAN
                ) {
                    return false
                }
                if (food.allergens.contains(com.nutrisnap.domain.model.Allergen.EGGS) ||
                    food.allergens.contains(com.nutrisnap.domain.model.Allergen.FISH) ||
                    food.allergens.contains(com.nutrisnap.domain.model.Allergen.SHELLFISH)
                ) {
                    return false
                }
            }
            DietaryPreference.EGGETARIAN -> {
                // Excludes meat and fish
                if (food.dietaryPreference == DietaryPreference.NON_VEGETARIAN) {
                    return false
                }
                if (food.allergens.contains(com.nutrisnap.domain.model.Allergen.FISH) ||
                    food.allergens.contains(com.nutrisnap.domain.model.Allergen.SHELLFISH)
                ) {
                    return false
                }
            }
            DietaryPreference.NON_VEGETARIAN -> {
                // All culinary preferences allowed, subject to allergens
            }
        }

        // 3. USER DISLIKES FILTER:
        for (dislike in profile.dislikes) {
            if (dislike.isNotBlank()) {
                val cleanDislike = dislike.trim().lowercase()
                if (food.name.lowercase().contains(cleanDislike) ||
                    (food.localName != null && food.localName.lowercase().contains(cleanDislike))
                ) {
                    return false
                }
            }
        }

        // 4. USER INTOLERANCES FILTER:
        for (intolerance in profile.intolerances) {
            if (intolerance.isNotBlank()) {
                val cleanIntolerance = intolerance.trim().lowercase()
                if (food.name.lowercase().contains(cleanIntolerance) ||
                    (food.localName != null && food.localName.lowercase().contains(cleanIntolerance))
                ) {
                    return false
                }
                // Check common lactose intolerance
                if (cleanIntolerance.contains("lactose") &&
                    food.allergens.contains(com.nutrisnap.domain.model.Allergen.DAIRY)
                ) {
                    return false
                }
            }
        }

        return true
    }

    /**
     * Filters a list of foods, retaining only those safe for the user.
     */
    fun filterSafeFoods(foods: List<FoodItem>, profile: UserProfile): List<FoodItem> {
        return foods.filter { isSafeForUser(it, profile) }
    }
}
