package com.example.polenta.data.repositories.interfaces

import com.example.polenta.domain.models.Ingredient
import com.example.polenta.domain.models.PantryItem

interface PantryRepository {
    fun getAll(): List<PantryItem>
    fun findByIngredient(ingredient: Ingredient): PantryItem?
    fun add(ingredient: Ingredient, quantity: Double)
    fun update(ingredient: Ingredient, newQuantity: Double)
    fun remove(ingredient: Ingredient)
    fun clear()
}