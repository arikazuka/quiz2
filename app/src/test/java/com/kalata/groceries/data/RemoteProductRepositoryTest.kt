package com.kalata.groceries.data

import com.kalata.groceries.data.remote.ProductApi
import com.kalata.groceries.data.repository.ApiResult
import com.kalata.groceries.data.repository.LoadError
import com.kalata.groceries.data.repository.RemoteProductRepository
import java.io.File
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Runs the real Retrofit stack against the JSON that is published on Beeceptor. */
class RemoteProductRepositoryTest {

    private val mock = Json.parseToJsonElement(File("../mock/products.json").readText()).jsonArray
    private val server = MockWebServer()
    private lateinit var repository: RemoteProductRepository

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()),
            )
            .build()
            .create(ProductApi::class.java)
        repository = RemoteProductRepository(api)
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `every product in the list has matching details`() = runTest {
        respond(mock.toString())
        val products = (repository.getProducts() as ApiResult.Success).data
        assertEquals("/products", server.takeRequest().url.encodedPath)
        assertEquals(16, products.size)

        products.forEach { product ->
            respond(mock.first { it.jsonObject["id"]?.jsonPrimitive?.content == product.id }.toString())
            val details = (repository.getProductDetails(product.id) as ApiResult.Success).data
            assertEquals("/products/${product.id}", server.takeRequest().url.encodedPath)
            assertEquals(product, details.product)
            assertTrue(details.description.isNotBlank())
        }
    }

    @Test
    fun `error status becomes a server failure`() = runTest {
        server.enqueue(MockResponse.Builder().code(500).build())
        assertEquals(ApiResult.Failure(LoadError.SERVER), repository.getProducts())
    }

    @Test
    fun `unreadable JSON becomes a server failure`() = runTest {
        respond("""{"unexpected": true}""")
        assertEquals(ApiResult.Failure(LoadError.SERVER), repository.getProducts())
    }

    @Test
    fun `unreachable server becomes a network failure`() = runTest {
        server.close()
        assertEquals(ApiResult.Failure(LoadError.NETWORK), repository.getProducts())
    }

    private fun respond(json: String) = server.enqueue(MockResponse.Builder().body(json).build())
}
