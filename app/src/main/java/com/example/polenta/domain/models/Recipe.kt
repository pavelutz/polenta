package com.example.polenta.domain.models

import com.example.polenta.domain.enums.Difficulty

data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val instructions: List<String>,
    val servings: Int,
    val preparationTime: Int,
    val difficulty: Difficulty,
    val ingredients: List<RecipeIngredient>
)