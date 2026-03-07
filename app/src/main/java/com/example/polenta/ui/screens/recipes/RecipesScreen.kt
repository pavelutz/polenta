package com.example.polenta.ui.screens.recipes

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.polenta.services.PantryService
import com.example.polenta.services.RecipeService

@Composable
fun RecipesScreen(
    recipeService: RecipeService,
    pantryService: PantryService
) {
    showAllRecipes(recipeService)
}

@Composable
fun showAllRecipes(
    recipeService: RecipeService
) {
    Column {
        Text("\n\n\n")
        Text("\n--- All Recipes ---")
        val recipes = recipeService.getAllRecipes()

        if (recipes.isEmpty()) {
            Text("No recipes found.")
        } else {
            recipes.forEach { recipe ->
                Text("${recipe.id}. ${recipe.name} (${recipe.difficulty}) - ${recipe.preparationTime} min")
            }
        }
    }
}