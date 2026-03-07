package com.example.polenta.ui.screens.ingredients

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.polenta.services.IngredientService

@Composable
fun IngredientsScreen(
    ingredientService: IngredientService
) {
    showAllIngredients(ingredientService)
}

@Composable
fun showAllIngredients(ingredientService: IngredientService) {
    Column {
        Text("\n\n\n\n\n\n\n")
        Text("All ingredients: ")
        val ingredients = ingredientService.getAllIngredients()

        if (ingredients.isEmpty()) {
            Text("No ingredients found.")
        }

        ingredients.forEach { ingredient ->
            Text("${ingredient.id}. ${ingredient.name} (${ingredient.unit})")
        }
    }
}