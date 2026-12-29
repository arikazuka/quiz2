package com.kalata.groceries.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.repository.ApiResult
import com.kalata.groceries.data.repository.BasketRepository
import com.kalata.groceries.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductListViewModel(
    private val productRepository: ProductRepository,
    private val basketRepository: BasketRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    // One-off events: no replay, so a snackbar is not shown again after rotation.
    private val _events = MutableSharedFlow<ProductListEvent>()
    val events: SharedFlow<ProductListEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            basketRepository.quantities.collect { quantities ->
                _uiState.update { it.copy(basketCount = quantities.values.sum()) }
            }
        }
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = productRepository.getProducts()
            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(isLoading = false, products = result.data)
                    is ApiResult.Failure -> state.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onCategorySelect(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onAddToBasket(product: Product) {
        basketRepository.add(product.id, quantity = 1)
        viewModelScope.launch { _events.emit(ProductListEvent.AddedToBasket(product.name)) }
    }
}
