package com.example.polenta.data.repositories.implementations

import com.example.polenta.data.repositories.interfaces.PantryRepository
import com.example.polenta.domain.models.Ingredient
import com.example.polenta.domain.models.PantryItem

class InMemoryPantryRepository: PantryRepository {

    private val pantryItems: MutableList<PantryItem> = mutableListOf()

    override fun getAll(): List<PantryItem> = pantryItems.toList()

    override fun findByIngredient(ingredient: Ingredient): PantryItem? =
        pantryItems.find { it.ingredient == ingredient }

    override fun add(ingredient: Ingredient, quantity: Double) {

        val existing = findByIngredient(ingredient)
        if (existing != null) {
            throw IllegalStateException("Ingredient already in pantry. Use update() to change quantity.")
        }
        pantryItems.add(PantryItem(ingredient, quantity))

    }

    override fun update(ingredient: Ingredient, newQuantity: Double) {

        val existing = findByIngredient(ingredient)
            ?: throw NoSuchElementException("Ingredient not found in pantry")
        existing.quantity = newQuantity

    }

    override fun remove(ingredient: Ingredient) {
        pantryItems.removeAll { it.ingredient == ingredient }
    }

    override fun clear() {
        pantryItems.clear()
    }

}