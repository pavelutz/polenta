package com.example.polenta.services

import com.example.polenta.domain.models.Ingredient
import com.example.polenta.domain.models.Recipe
import com.example.polenta.domain.models.RecipeIngredient

class CookingService(
    private val pantryService: PantryService,
    private val recipeService: RecipeService
) {

    fun canCook(recipe: Recipe): Boolean {
        return recipeService.getRecommendedRecipes().contains(recipe)
    }

    fun cookRecipe(recipe: Recipe): CookingResult {
        if (!canCook(recipe)) {
            val missing = recipeService.getMissingIngredients(recipe)
            return CookingResult.Failure(missing)
        }

        for (recipeIngredient in recipe.ingredients) {
            pantryService.removeFromPantry(
                recipeIngredient.ingredient.id,
                recipeIngredient.quantity
            )
        }

        return CookingResult.Success
    }

    fun scaleRecipe(recipe: Recipe, factor: Double): Recipe {
        val scaledIngredients = recipe.ingredients.map {
            RecipeIngredient(it.ingredient, it.quantity * factor)
        }
        return recipe.copy(
            ingredients = scaledIngredients,
            servings = (recipe.servings * factor).toInt()
        )
    }
}

sealed class CookingResult {
    object Success: CookingResult()
    data class Failure(val missingIngredients: Map<Ingredient, Double>): CookingResult()
}