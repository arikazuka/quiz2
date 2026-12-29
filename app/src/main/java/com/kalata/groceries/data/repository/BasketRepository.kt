package com.kalata.groceries.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Basket and favourites live in memory, so both screens stay in sync until the app is closed. */
class BasketRepository {

    private val _quantities = MutableStateFlow<Map<String, Int>>(emptyMap())
    val quantities: StateFlow<Map<String, Int>> = _quantities.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    fun add(productId: String, quantity: Int) {
        require(quantity > 0) { "quantity must be positive" }
        _quantities.update { it + (productId to (it[productId] ?: 0) + quantity) }
    }

    fun toggleFavorite(productId: String) {
        _favorites.update { if (productId in it) it - productId else it + productId }
    }
}
