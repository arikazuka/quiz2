package com.kalata.groceries.ui

import app.cash.turbine.test
import com.kalata.groceries.data.repository.BasketRepository
import com.kalata.groceries.data.repository.LoadError
import com.kalata.groceries.ui.details.ProductDetailsEvent
import com.kalata.groceries.ui.details.ProductDetailsUiState
import com.kalata.groceries.ui.details.ProductDetailsViewModel
import com.kalata.groceries.ui.products.ProductListEvent
import com.kalata.groceries.ui.products.ProductListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val products = FakeProductRepository()
    private val basket = BasketRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `list filters by category and query`() {
        val viewModel = ProductListViewModel(products, basket)
        assertEquals(listOf(banana, milk), viewModel.uiState.value.visibleProducts)

        viewModel.onCategorySelect("Fruit")
        assertEquals(listOf(banana), viewModel.uiState.value.visibleProducts)

        viewModel.onQueryChange("milk")
        assertTrue(viewModel.uiState.value.visibleProducts.isEmpty())

        viewModel.onCategorySelect(null)
        assertEquals(listOf(milk), viewModel.uiState.value.visibleProducts)
    }

    @Test
    fun `list recovers from an error on retry`() {
        products.error = LoadError.NETWORK
        val viewModel = ProductListViewModel(products, basket)
        assertEquals(LoadError.NETWORK, viewModel.uiState.value.error)

        products.error = null
        viewModel.load()
        assertNull(viewModel.uiState.value.error)
        assertEquals(2, viewModel.uiState.value.products.size)
    }

    @Test
    fun `adding from the list updates the count and emits an event`() = runTest {
        val viewModel = ProductListViewModel(products, basket)
        viewModel.events.test {
            viewModel.onAddToBasket(milk)
            assertEquals(ProductListEvent.AddedToBasket("Whole Milk"), awaitItem())
        }
        assertEquals(1, viewModel.uiState.value.basketCount)
    }

    @Test
    fun `details keep the quantity in range and total in step`() {
        val viewModel = ProductDetailsViewModel("banana", products, basket)
        viewModel.onDecrease()
        assertEquals(1, viewModel.uiState.value.quantity)

        viewModel.onIncrease()
        viewModel.onIncrease()
        assertEquals(7.5, viewModel.uiState.value.totalPrice, 0.001)

        repeat(ProductDetailsUiState.MAX_QUANTITY) { viewModel.onIncrease() }
        assertEquals(ProductDetailsUiState.MAX_QUANTITY, viewModel.uiState.value.quantity)
    }

    @Test
    fun `adding from details puts the chosen quantity in the shared basket`() = runTest {
        val viewModel = ProductDetailsViewModel("banana", products, basket)
        viewModel.onIncrease()
        viewModel.events.test {
            viewModel.onAddToBasket()
            assertEquals(ProductDetailsEvent.AddedToBasket("Ripe Bananas", 2), awaitItem())
        }
        assertEquals(mapOf("banana" to 2), basket.quantities.value)
    }

    @Test
    fun `favourite survives reopening the details`() {
        ProductDetailsViewModel("banana", products, basket).onToggleFavorite()
        assertTrue(ProductDetailsViewModel("banana", products, basket).uiState.value.isFavorite)
        assertFalse(ProductDetailsViewModel("milk", products, basket).uiState.value.isFavorite)
    }
}
