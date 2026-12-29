package com.kalata.groceries.data

import com.kalata.groceries.data.remote.BundledFallbackInterceptor
import java.io.IOException
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class BundledFallbackInterceptorTest {

    private val server = MockWebServer()

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.close()

    @Test
    fun `JSON from the endpoint is passed through`() {
        server.enqueue(json("""[{"id":"remote"}]"""))
        assertEquals(200 to """[{"id":"remote"}]""", get("products"))
    }

    @Test
    fun `used up daily limit falls back to bundled products`() {
        server.enqueue(MockResponse.Builder().code(429).build())
        assertEquals(200 to BUNDLED, get("products"))
    }

    @Test
    fun `expired endpoint that answers with text falls back to the bundled product`() {
        server.enqueue(MockResponse.Builder().addHeader("Content-Type", "text/plain").body("Hey").build())
        assertEquals(200 to """{"id":"milk"}""", get("products/milk"))
    }

    @Test
    fun `without an endpoint nothing is requested`() {
        assertEquals(200 to BUNDLED, get("products", hasEndpoint = false))
        assertEquals(404, get("products/unknown", hasEndpoint = false).first)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `being offline is still reported`() {
        val url = server.url("/products")
        server.close()
        assertThrows(IOException::class.java) {
            client(hasEndpoint = true).newCall(Request.Builder().url(url).build()).execute()
        }
    }

    private fun json(body: String) =
        MockResponse.Builder().addHeader("Content-Type", "application/json").body(body).build()

    private fun client(hasEndpoint: Boolean) = OkHttpClient.Builder()
        .addInterceptor(BundledFallbackInterceptor(hasEndpoint) { BUNDLED })
        .build()

    private fun get(path: String, hasEndpoint: Boolean = true): Pair<Int, String> =
        client(hasEndpoint).newCall(Request.Builder().url(server.url("/$path")).build()).execute()
            .use { it.code to it.body.string() }

    private companion object {
        const val BUNDLED = """[{"id":"banana"},{"id":"milk"}]"""
    }
}
