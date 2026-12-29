package com.kalata.groceries.data.model

/** What a card in the product list needs. */
data class Product(
    val id: String,
    val name: String,
    val unit: String,
    val price: Double,
    val category: String,
    val imageUrl: String,
)
