package com.kalata.groceries.data.model

data class ProductDetails(
    val product: Product,
    val rating: Double,
    val description: String,
    val nutrition: Nutrition,
)

data class Nutrition(
    val servingSize: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
)
