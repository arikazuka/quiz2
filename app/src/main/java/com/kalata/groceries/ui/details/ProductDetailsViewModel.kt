package com.kalata.groceries.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class ProductDetailsViewModel(
    private val productId: String,
    private val productRepository: ProductRepository,
    private val basketRepository: BasketRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState: StateFlow<ProductDetailsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductDetailsEvent>()
    val events: SharedFlow<ProductDetailsEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            basketRepository.favorites.collect { favorites ->
                _uiState.update { it.copy(isFavorite = productId in favorites) }
            }
        }
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = productRepository.getProductDetails(productId)
            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(isLoading = false, details = result.data)
                    is ApiResult.Failure -> state.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    fun onIncrease() {
        _uiState.update { if (it.canIncrease) it.copy(quantity = it.quantity + 1) else it }
    }

    fun onDecrease() {
        _uiState.update { if (it.canDecrease) it.copy(quantity = it.quantity - 1) else it }
    }

    fun onToggleFavorite() {
        basketRepository.toggleFavorite(productId)
    }

    fun onAddToBasket() {
        val state = _uiState.value
        val product = state.details?.product ?: return
        basketRepository.add(product.id, state.quantity)
        viewModelScope.launch {
            _events.emit(ProductDetailsEvent.AddedToBasket(product.name, state.quantity))
        }
    }
}
