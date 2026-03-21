package com.example.polenta.data.repositories.implementations

import android.content.Context
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import com.example.polenta.data.repositories.interfaces.IngredientRepository
import com.example.polenta.domain.models.Ingredient
import com.example.polenta.domain.enums.MeasurementUnit
import java.io.InputStreamReader
import java.io.BufferedReader

private const val TAG = "IngredientRepo"

@Serializable
data class IngredientJson(
    val id: Int,
    val name: String,
    val unit: String
)

class InMemoryIngredientRepository(
    private val context: Context
) : IngredientRepository {

    private val ingredients: List<Ingredient> by lazy {
        loadIngredientsFromJson()
    }

    private fun loadIngredientsFromJson(): List<Ingredient> {
        return try {
            Log.d(TAG, "=== Starting JSON load ===")

            val assetFiles = context.assets.list("")
            Log.d(TAG, "Files in assets: ${assetFiles?.joinToString() ?: "none"}")

            if (assetFiles?.contains("ingredients.json") != true) {
                Log.e(TAG, "ingredients.json NOT found in assets!")
                Log.d(TAG, "Falling back to hardcoded ingredients")
                return getHardcodedIngredients()
            }

            Log.d(TAG, "ingredients.json found, attempting to read...")
            val inputStream = context.assets.open("ingredients.json")
            val jsonString = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }

            Log.d(TAG, "JSON loaded successfully")
            Log.d(TAG, "JSON content: $jsonString")

            val ingredientsJson = Json.decodeFromString<List<IngredientJson>>(jsonString)

            Log.d(TAG, "Parsed ${ingredientsJson.size} ingredients from JSON")

            val result = ingredientsJson.map { json ->
                try {
                    val unit = MeasurementUnit.valueOf(json.unit)
                    Ingredient(
                        id = json.id,
                        name = json.name,
                        unit = unit
                    )
                } catch (e: IllegalArgumentException) {
                    Log.e(TAG, "Invalid unit '${json.unit}' for ingredient ${json.name}", e)
                    throw e
                }
            }

            Log.d(TAG, "Successfully created ${result.size} ingredients")
            result.forEach { Log.d(TAG, "  - ${it.id}: ${it.name} (${it.unit})") }

            result
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load from JSON", e)
            Log.d(TAG, "Falling back to hardcoded ingredients")
            getHardcodedIngredients()
        }
    }

    private fun getHardcodedIngredients(): List<Ingredient> {
        Log.d(TAG, "Using hardcoded ingredients as fallback")
        return listOf(
            Ingredient(1, "Flour", MeasurementUnit.CUP),
            Ingredient(2, "Eggs", MeasurementUnit.PIECE),
            Ingredient(3, "Milk", MeasurementUnit.CUP),
            Ingredient(4, "Butter", MeasurementUnit.TABLESPOON),
            Ingredient(5, "Sugar", MeasurementUnit.CUP),
            Ingredient(6, "Salt", MeasurementUnit.TEASPOON),
            Ingredient(7, "Baking Powder", MeasurementUnit.TEASPOON),
            Ingredient(8, "Rice", MeasurementUnit.CUP),
            Ingredient(9, "Chicken Breast", MeasurementUnit.PIECE),
            Ingredient(10, "Olive Oil", MeasurementUnit.TABLESPOON)
        )
    }

    override fun getAll(): List<Ingredient> {
        Log.d(TAG, "getAll() called, returning ${ingredients.size} ingredients")
        return ingredients
    }

    override fun findById(id: Int): Ingredient? {
        val result = ingredients.find { it.id == id }
        Log.d(TAG, "findById($id) returned: ${result?.name ?: "null"}")
        return result
    }

    override fun findByName(name: String): Ingredient? =
        ingredients.find { it.name.equals(name, ignoreCase = true) }
}