package com.kalata.groceries.di

import android.content.Context
import com.kalata.groceries.data.remote.BundledFallbackInterceptor
import com.kalata.groceries.data.remote.ProductApi
import com.kalata.groceries.data.repository.BasketRepository
import com.kalata.groceries.data.repository.ProductRepository
import com.kalata.groceries.data.repository.RemoteProductRepository
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Hand-written dependency container; one instance lives as long as the application. */
class AppContainer(context: Context, baseUrl: String) {

    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply { debugInterceptors().forEach(::addInterceptor) }
        .addInterceptor(
            BundledFallbackInterceptor(hasEndpoint = baseUrl.isNotEmpty()) {
                context.assets.open("products.json").bufferedReader().use { it.readText() }
            },
        )
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl.ifEmpty { PLACEHOLDER_URL })
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val productRepository: ProductRepository =
        RemoteProductRepository(retrofit.create(ProductApi::class.java))

    val basketRepository = BasketRepository()

    private companion object {
        /** Retrofit needs a valid URL even when no endpoint is configured. */
        const val PLACEHOLDER_URL = "https://mock.invalid/"
    }
}
