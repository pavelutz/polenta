package com.example.polenta.data.repositories.interfaces

import com.example.polenta.domain.models.Ingredient

interface IngredientRepository {
    fun getAll(): List<Ingredient>
    fun findById(id: Int): Ingredient?
    fun findByName(name: String): Ingredient?
}