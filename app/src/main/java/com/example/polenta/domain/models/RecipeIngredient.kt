package com.example.polenta.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredient(
    val ingredient: Ingredient,
    val quantity: Double
)