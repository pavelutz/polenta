package com.example.polenta.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.polenta.domain.models.Ingredient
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
        FilledCardExample()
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

@Composable
fun FilledCardExample() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier
            .size(width = 240.dp, height = 100.dp)
    ) {
        Text(
            text = "Filled",
            modifier = Modifier
                .padding(16.dp),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun IngredientCard(
    ingredient: Ingredient,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = modifier
            .size(width = 240.dp, height = 100.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = ingredient.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Unit: ${ingredient.unit.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}