package com.kalata.groceries.ui.products

import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.repository.LoadError

data class ProductListUiState(
    val isLoading: Boolean = true,
    val error: LoadError? = null,
    val products: List<Product> = emptyList(),
    val query: String = "",
    val selectedCategory: String? = null,
    val basketCount: Int = 0,
) {
    val categories: List<String> = products.map { it.category }.distinct()

    val visibleProducts: List<Product> = products.filter { product ->
        (selectedCategory == null || product.category == selectedCategory) &&
            product.name.contains(query.trim(), ignoreCase = true)
    }
}

sealed interface ProductListEvent {
    data class AddedToBasket(val productName: String) : ProductListEvent
}
