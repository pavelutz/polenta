package com.example.polenta.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.polenta.services.PantryService
import com.example.polenta.services.IngredientService
import com.example.polenta.services.RecipeService

@Composable
fun HomeScreen(
    pantryService: PantryService,
    ingredientService: IngredientService,
    recipeService: RecipeService
) {
    Column {
        showPantryContents(pantryService, ingredientService)
        showCookableRecipes(recipeService)
    }
}

@Composable
fun showPantryContents(
    pantryService: PantryService,
    ingredientService: IngredientService
) {
    Column {
        Text("\n\n\n\n\n\n\n")
        val items = pantryService.getPantryContents()

        if (items.isEmpty()) {
            Text("Your pantry is empty.")
        } else {
            items.forEach { item ->
                Text("${item.ingredient.name}: ${item.quantity} ${item.ingredient.unit}")
            }
        }
    }
}

@Composable
fun showCookableRecipes(
    recipeService: RecipeService
) {
    Column {
        Text("\n\n")
        Text("Recipes You Can Cook")
        val cookable = recipeService.getRecommendedRecipes()

        if (cookable.isEmpty()) {
            Text("You don't have enough ingredients to cook anything.")
        }

        cookable.forEach { recipe ->
            Text("${recipe.id}. ${recipe.name}")
        }
    }
}