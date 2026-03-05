package com.example.polenta.data.repositories.interfaces

import com.example.polenta.domain.enums.Difficulty
import com.example.polenta.domain.models.Ingredient
import com.example.polenta.domain.models.Recipe

interface RecipeRepository {
    fun getAll(): List<Recipe>
    fun findById(id: Int): Recipe?
    fun findByName(name: String): Recipe?
    fun findByIngredient(ingredient: Ingredient): List<Recipe>
    fun findByDifficulty(difficulty: Difficulty): List<Recipe>
}