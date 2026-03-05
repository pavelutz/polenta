package com.example.polenta.domain.models

import com.example.polenta.domain.enums.MeasurementUnit

data class Ingredient(
    val id: Int,
    val name: String,
    val unit: MeasurementUnit
)