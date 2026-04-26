package com.example.polenta.data.repositories.implementations

import android.content.Context
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import com.example.polenta.data.repositories.interfaces.RecipeRepository
import com.example.polenta.domain.enums.*
import com.example.polenta.domain.models.*
import java.io.InputStreamReader
import java.io.BufferedReader

private const val TAG = "RecipeRepo"

@Serializable
data class RecipeIngredientJson(
    val ingredientId: Int,
    val amount: Double
)

@Serializable
data class RecipeJson(
    val id: Int,
    val name: String,
    val description: String,
    val instructions: List<String>,
    val servings: Int,
    val preparationTime: Int,
    val difficulty: String,
    val ingredients: List<RecipeIngredientJson>
)

class InMemoryRecipeRepository(
    private val context: Context,
    private val ingredientRepository: com.example.polenta.data.repositories.interfaces.IngredientRepository
) : RecipeRepository {

    private val recipes: List<Recipe> by lazy {
        loadRecipesFromJson()
    }

    private fun loadRecipesFromJson(): List<Recipe> {
        return try {
            Log.d(TAG, "=== Starting JSON load ===")

            val assetFiles = context.assets.list("")
            Log.d(TAG, "Files in assets: ${assetFiles?.joinToString() ?: "none"}")

            if (assetFiles?.contains("recipes.json") != true) {
                Log.e(TAG, "recipes.json NOT found in assets!")
                Log.d(TAG, "Falling back to hardcoded recipes")
                return getHardcodedRecipes()
            }

            Log.d(TAG, "recipes.json found, attempting to read...")
            val inputStream = context.assets.open("recipes.json")
            val jsonString = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }

            Log.d(TAG, "JSON loaded successfully")
            Log.d(TAG, "JSON content: $jsonString")

            val recipesJson = Json.decodeFromString<List<RecipeJson>>(jsonString)

            Log.d(TAG, "Parsed ${recipesJson.size} recipes from JSON")

            val result = recipesJson.map { json ->
                try {
                    val difficulty = Difficulty.valueOf(json.difficulty)

                    val ingredients = json.ingredients.map { ingredientJson ->
                        val ingredient = ingredientRepository.findById(ingredientJson.ingredientId)
                        if (ingredient == null) {
                            Log.e(TAG, "Ingredient with id ${ingredientJson.ingredientId} not found for recipe ${json.name}")
                            throw IllegalArgumentException("Ingredient ${ingredientJson.ingredientId} not found")
                        }
                        RecipeIngredient(ingredient, ingredientJson.amount)
                    }

                    Recipe(
                        id = json.id,
                        name = json.name,
                        description = json.description,
                        instructions = json.instructions,
                        servings = json.servings,
                        preparationTime = json.preparationTime,
                        difficulty = difficulty,
                        ingredients = ingredients
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse recipe ${json.name}", e)
                    throw e
                }
            }

            Log.d(TAG, "Successfully created ${result.size} recipes")
            result.forEach { Log.d(TAG, "  - ${it.id}: ${it.name} (${it.difficulty})") }

            result
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load from JSON", e)
            Log.d(TAG, "Falling back to hardcoded recipes")
            getHardcodedRecipes()
        }
    }

    private fun getHardcodedRecipes(): List<Recipe> {
        Log.d(TAG, "Using hardcoded recipes as fallback")

        val eggs = ingredientRepository.findById(2) ?: Ingredient(2, "Eggs", MeasurementUnit.PIECE)
        val milk = ingredientRepository.findById(3) ?: Ingredient(3, "Milk", MeasurementUnit.CUP)
        val butter = ingredientRepository.findById(4) ?: Ingredient(4, "Butter", MeasurementUnit.TABLESPOON)
        val flour = ingredientRepository.findById(1) ?: Ingredient(1, "Flour", MeasurementUnit.CUP)
        val sugar = ingredientRepository.findById(5) ?: Ingredient(5, "Sugar", MeasurementUnit.CUP)
        val salt = ingredientRepository.findById(6) ?: Ingredient(6, "Salt", MeasurementUnit.TEASPOON)
        val bakingPowder = ingredientRepository.findById(7) ?: Ingredient(7, "Baking Powder", MeasurementUnit.TEASPOON)

        return listOf(
            Recipe(
                id = 1,
                name = "Scrambled Eggs",
                description = "Fluffy scrambled eggs perfect for breakfast",
                instructions = listOf(
                    "Crack eggs into a bowl and beat well",
                    "Add a splash of milk and mix",
                    "Pour into buttered pan over medium heat",
                    "Stir gently until cooked to your liking"
                ),
                servings = 1,
                preparationTime = 5,
                difficulty = Difficulty.EASY,
                ingredients = listOf(
                    RecipeIngredient(eggs, 2.0),
                    RecipeIngredient(milk, 0.25),
                    RecipeIngredient(butter, 1.0)
                )
            ),
            Recipe(
                id = 2,
                name = "Pancakes",
                description = "Simple fluffy pancakes",
                instructions = listOf(
                    "Mix dry ingredients in a bowl",
                    "Add milk and eggs, whisk until smooth",
                    "Pour batter onto hot griddle",
                    "Flip when bubbles form, cook until golden"
                ),
                servings = 2,
                preparationTime = 15,
                difficulty = Difficulty.EASY,
                ingredients = listOf(
                    RecipeIngredient(flour, 1.0),
                    RecipeIngredient(milk, 0.75),
                    RecipeIngredient(eggs, 1.0),
                    RecipeIngredient(sugar, 1.0),
                    RecipeIngredient(bakingPowder, 2.0),
                    RecipeIngredient(salt, 0.5),
                    RecipeIngredient(butter, 2.0)
                )
            )
        )
    }

    override fun getAll(): List<Recipe> {
        Log.d(TAG, "getAll() called, returning ${recipes.size} recipes")
        return recipes
    }

    override fun findById(id: Int): Recipe? {
        val result = recipes.find { it.id == id }
        Log.d(TAG, "findById($id) returned: ${result?.name ?: "null"}")
        return result
    }

    override fun findByName(name: String): Recipe? =
        recipes.find { it.name.equals(name, ignoreCase = true) }

    override fun findByIngredient(ingredient: Ingredient): List<Recipe> =
        recipes.filter { recipe ->
            recipe.ingredients.any { it.ingredient == ingredient }
        }

    override fun findByDifficulty(difficulty: Difficulty): List<Recipe> =
        recipes.filter { it.difficulty == difficulty }
}