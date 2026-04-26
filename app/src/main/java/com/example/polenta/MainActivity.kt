package com.example.polenta

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.polenta.ui.theme.PolentaTheme
import com.example.polenta.ui.screens.home.HomeScreen
import com.example.polenta.ui.screens.recipes.RecipesScreen
import com.example.polenta.ui.screens.ingredients.IngredientsScreen
import com.example.polenta.services.*
import com.example.polenta.data.repositories.interfaces.*
import com.example.polenta.data.repositories.implementations.*

private const val TAG = "PolentaApp"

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
    val context = LocalContext.current

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryTrigger by remember { mutableStateOf(0) }
    var currentDestination by rememberSaveable {
        mutableStateOf(AppDestinations.HOME)
    }

    val ingredientRepository = remember {
        InMemoryIngredientRepository(context)
    }
    val pantryRepository = remember {
        InMemoryPantryRepository()
    }
    val recipeRepository = remember {
        InMemoryRecipeRepository(context, ingredientRepository)
    }

    val ingredientService = remember {
        IngredientService(ingredientRepository)
    }
    val pantryService = remember {
        PantryService(pantryRepository, ingredientService)
    }
    val recipeService = remember {
        RecipeService(recipeRepository, pantryService)
    }

    LaunchedEffect(retryTrigger) {
        try {
            Log.d(TAG, "=== Initialization Start ===")

            val ingredients = ingredientRepository.getAll()
            Log.d(TAG, "Loaded ${ingredients.size} ingredients")

            if (ingredients.isEmpty()) {
                throw IllegalStateException("No ingredients loaded")
            }

            val ingredient1 = ingredientRepository.findById(1)
            Log.d(TAG, "Ingredient with id 1: ${ingredient1?.name ?: "NOT FOUND"}")

            if (ingredient1 == null) {
                throw IllegalStateException("Ingredient with id 1 not found after loading")
            }

            Log.d(TAG, "Adding ingredients to pantry...")
            pantryService.addToPantry(1, 5.0)
            pantryService.addToPantry(2, 5.0)
            pantryService.addToPantry(3, 5.0)
            pantryService.addToPantry(4, 5.0)
            pantryService.addToPantry(5, 5.0)
            pantryService.addToPantry(6, 5.0)
            pantryService.addToPantry(7, 5.0)
            pantryService.addToPantry(8, 5.0)
            pantryService.addToPantry(9, 5.0)
            pantryService.addToPantry(10, 5.0)

            Log.d(TAG, "=== Initialization Complete ===")
            isLoading = false
            errorMessage = null
        } catch (e: Exception) {
            Log.e(TAG, "Initialization failed", e)
            errorMessage = e.message ?: "Unknown error occurred"
            isLoading = false
        }
    }

    when {
        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading ingredients...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        errorMessage != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Error loading app",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = errorMessage ?: "Unknown error",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            retryTrigger++
                        }
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        else -> {
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    AppDestinations.entries.forEach { destination ->
                        item(
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) },
                            selected = destination == currentDestination,
                            onClick = { currentDestination = destination }
                        )
                    }
                }
            ) {
                when (currentDestination) {
                    AppDestinations.HOME -> HomeScreen(
                        pantryService,
                        ingredientService,
                        recipeService
                    )
                    AppDestinations.RECIPES -> RecipesScreen(
                        recipeService,
                        pantryService
                    )
                    AppDestinations.INGREDIENTS -> IngredientsScreen(
                        ingredientService
                    )
                }
            }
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