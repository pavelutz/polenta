package com.example.polenta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.polenta.ui.theme.PolentaTheme
import com.example.polenta.ui.screens.home.HomeScreen
import com.example.polenta.ui.screens.recipes.RecipesScreen
import com.example.polenta.ui.screens.ingredients.IngredientsScreen
import com.example.polenta.services.*
import com.example.polenta.data.repositories.interfaces.*
import com.example.polenta.data.repositories.implementations.*
import com.example.polenta.services.PantryService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PolentaTheme {
                PolentaApp()
            }
        }
    }
}

@Composable
fun PolentaApp() {

    var currentDestination by rememberSaveable { mutableStateOf(com.example.polenta.AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            com.example.polenta.AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        val ingredientRepository = InMemoryIngredientRepository()
        val pantryRepository = InMemoryPantryRepository()
        val recipeRepository = InMemoryRecipeRepository()

        val ingredientService = IngredientService(ingredientRepository)
        val pantryService = PantryService(pantryRepository, ingredientService)
        val recipeService = RecipeService(recipeRepository, pantryService)

        pantryService.addToPantry(1,5.0)
        pantryService.addToPantry(2,5.0)
        pantryService.addToPantry(3,5.0)
        pantryService.addToPantry(4,5.0)
        pantryService.addToPantry(5,5.0)
        pantryService.addToPantry(6,5.0)
        pantryService.addToPantry(7,5.0)
        pantryService.addToPantry(8,5.0)
        pantryService.addToPantry(9,5.0)
        pantryService.addToPantry(10,5.0)

        when (currentDestination) {
            AppDestinations.HOME -> HomeScreen(pantryService, ingredientService, recipeService)
            AppDestinations.RECIPES -> RecipesScreen(recipeService, pantryService)
            AppDestinations.INGREDIENTS -> IngredientsScreen(ingredientService)
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    RECIPES("Recipes", Icons.Default.Favorite),
    INGREDIENTS("Ingredients", Icons.Default.AccountBox),
}