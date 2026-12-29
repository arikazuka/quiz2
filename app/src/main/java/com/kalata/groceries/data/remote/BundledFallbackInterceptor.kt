package com.kalata.groceries.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Answers from the bundled `products.json` when Beeceptor cannot: no endpoint is configured, the
 * free daily limit is used up (429), or the endpoint has expired and no longer returns JSON.
 *
 * Being offline is not covered up: that still reaches the screen as an error with a retry button.
 */
class BundledFallbackInterceptor(
    private val hasEndpoint: Boolean,
    readBundledJson: () -> String,
) : Interceptor {

    private val products: JsonArray by lazy { Json.parseToJsonElement(readBundledJson()).jsonArray }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!hasEndpoint) return bundledResponse(request)

        val response = chain.proceed(request)
        if (response.isSuccessful && response.body.contentType()?.subtype == "json") return response
        response.close()
        return bundledResponse(request)
    }

    private fun bundledResponse(request: Request): Response {
        val path = request.url.pathSegments
        val body: JsonElement? = when {
            path == listOf("products") -> products
            path.size == 2 && path[0] == "products" -> products.find {
                it.jsonObject["id"]?.jsonPrimitive?.content == path[1]
            }
            else -> null
        }
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(if (body != null) 200 else 404)
            .message(if (body != null) "OK" else "Not Found")
            .body((body?.toString() ?: "{}").toResponseBody("application/json".toMediaType()))
            .build()
    }
}
