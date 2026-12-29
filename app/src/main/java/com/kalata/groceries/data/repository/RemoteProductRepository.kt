package com.kalata.groceries.data.repository

import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.model.ProductDetails
import com.kalata.groceries.data.remote.ProductApi
import com.kalata.groceries.data.remote.toModel
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class RemoteProductRepository(private val api: ProductApi) : ProductRepository {

    override suspend fun getProducts(): ApiResult<List<Product>> = request {
        api.getProducts().map { it.toModel() }
    }

    override suspend fun getProductDetails(id: String): ApiResult<ProductDetails> = request {
        api.getProduct(id).toModel()
    }

    private inline fun <T> request(block: () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: IOException) {
        ApiResult.Failure(LoadError.NETWORK)
    } catch (e: HttpException) {
        ApiResult.Failure(LoadError.SERVER)
    } catch (e: SerializationException) {
        ApiResult.Failure(LoadError.SERVER)
    }
}
