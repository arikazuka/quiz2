package com.kalata.groceries.ui.details

import com.kalata.groceries.data.model.ProductDetails
import com.kalata.groceries.data.repository.LoadError

data class ProductDetailsUiState(
    val isLoading: Boolean = true,
    val error: LoadError? = null,
    val details: ProductDetails? = null,
    val quantity: Int = 1,
    val isFavorite: Boolean = false,
) {
    val totalPrice: Double = (details?.product?.price ?: 0.0) * quantity
    val canDecrease: Boolean = quantity > 1
    val canIncrease: Boolean = quantity < MAX_QUANTITY

    companion object {
        const val MAX_QUANTITY = 20
    }
}

sealed interface ProductDetailsEvent {
    data class AddedToBasket(val productName: String, val quantity: Int) : ProductDetailsEvent
}
