package com.example.polenta.domain.enums

enum class MeasurementUnit {
    PIECE, CUP, GRAM, KILOGRAM, LITRE, TABLESPOON, TEASPOON;

    val displayName: String
        get() = when(this) {
            PIECE -> "pieces"
            CUP -> "cups"
            GRAM -> "grams"
            KILOGRAM -> "kilograms"
            LITRE -> "litres"
            TABLESPOON -> "tablespoons"
            TEASPOON -> "teaspoons"
        }
}