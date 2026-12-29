package com.kalata.groceries.ui

import com.kalata.groceries.data.model.Nutrition
import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.model.ProductDetails
import com.kalata.groceries.data.repository.ApiResult
import com.kalata.groceries.data.repository.LoadError
import com.kalata.groceries.data.repository.ProductRepository

val banana = Product("banana", "Ripe Bananas", "6 pcs", 2.5, "Fruit", "")
val milk = Product("milk", "Whole Milk", "1 l", 1.7, "Dairy", "")

class FakeProductRepository(var error: LoadError? = null) : ProductRepository {

    override suspend fun getProducts(): ApiResult<List<Product>> =
        error?.let { ApiResult.Failure(it) } ?: ApiResult.Success(listOf(banana, milk))

    override suspend fun getProductDetails(id: String): ApiResult<ProductDetails> =
        error?.let { ApiResult.Failure(it) } ?: ApiResult.Success(
            ProductDetails(
                product = listOf(banana, milk).first { it.id == id },
                rating = 4.5,
                description = "Description",
                nutrition = Nutrition("100 g", 89, 1.1, 23.0, 0.3),
            ),
        )
}
