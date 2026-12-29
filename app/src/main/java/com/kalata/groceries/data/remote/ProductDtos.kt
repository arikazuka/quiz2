package com.kalata.groceries.data.remote

import com.kalata.groceries.data.model.Nutrition
import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.model.ProductDetails
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: String,
    val name: String,
    val unit: String,
    val price: Double,
    val category: String,
    val imageUrl: String,
)

@Serializable
data class ProductDetailsDto(
    val id: String,
    val name: String,
    val unit: String,
    val price: Double,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val description: String,
    val nutrition: NutritionDto,
)

@Serializable
data class NutritionDto(
    val servingSize: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
)

fun ProductDto.toModel() = Product(id, name, unit, price, category, imageUrl)

fun ProductDetailsDto.toModel() = ProductDetails(
    product = Product(id, name, unit, price, category, imageUrl),
    rating = rating,
    description = description,
    nutrition = Nutrition(
        servingSize = nutrition.servingSize,
        calories = nutrition.calories,
        proteinGrams = nutrition.proteinGrams,
        carbsGrams = nutrition.carbsGrams,
        fatGrams = nutrition.fatGrams,
    ),
)
