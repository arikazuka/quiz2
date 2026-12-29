package com.kalata.groceries.data.repository

import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.model.ProductDetails

interface ProductRepository {
    suspend fun getProducts(): ApiResult<List<Product>>
    suspend fun getProductDetails(id: String): ApiResult<ProductDetails>
}
