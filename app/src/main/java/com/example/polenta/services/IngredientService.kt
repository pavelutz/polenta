package com.example.polenta.services

import com.example.polenta.data.repositories.interfaces.IngredientRepository
import com.example.polenta.domain.models.Ingredient

class IngredientService(
    private val ingredientRepository: IngredientRepository
) {
    fun getAllIngredients(): List<Ingredient> = ingredientRepository.getAll()

    fun findIngredientById(id: Int): Ingredient? = ingredientRepository.findById(id)

    fun findIngredientByName(name: String): Ingredient? = ingredientRepository.findByName(name)

    fun searchIngredients(query: String): List<Ingredient> =
        ingredientRepository.getAll().filter {
            it.name.contains(query, ignoreCase = true )
        }
}