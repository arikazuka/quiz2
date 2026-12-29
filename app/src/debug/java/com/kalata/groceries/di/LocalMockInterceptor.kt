package com.kalata.groceries.di

import android.content.res.AssetManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** Answers `GET /products` and `GET /products/{id}` the way the Beeceptor endpoint does. */
internal class LocalMockInterceptor(private val assets: AssetManager) : Interceptor {

    private val products: JsonArray by lazy {
        val json = assets.open("products.json").bufferedReader().use { it.readText() }
        Json.parseToJsonElement(json).jsonArray
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val path = chain.request().url.pathSegments
        val body: JsonElement? = when {
            path == listOf("products") -> products
            path.size == 2 && path[0] == "products" -> products.find {
                it.jsonObject["id"]?.jsonPrimitive?.content == path[1]
            }
            else -> null
        }
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(if (body != null) 200 else 404)
            .message(if (body != null) "OK" else "Not Found")
            .body((body?.toString() ?: "{}").toResponseBody("application/json".toMediaType()))
            .build()
    }
}
