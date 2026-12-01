package com.geely.watch.network

import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal HTTPS transport with platform TLS validation and bounded timeouts.
 * Authentication, request signing and endpoint selection remain the
 * responsibility of the repository/provider layer.
 */
class SecureHttpTransport(
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 15_000
) {
    data class Response(val statusCode: Int, val body: String)

    fun getJson(url: String, headers: Map<String, String> = emptyMap()): Response =
        execute("GET", url, headers, null)

    fun postJson(url: String, headers: Map<String, String>, body: String): Response =
        execute("POST", url, headers, body)

    private fun execute(
        method: String,
        url: String,
        headers: Map<String, String>,
        body: String?
    ): Response {
        require(url.startsWith("https://", ignoreCase = true)) { "仅允许 HTTPS 请求" }
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            requestMethod = method
            setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) ->
                require(name.isNotBlank() && value.isNotBlank())
                setRequestProperty(name, value)
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (body != null) {
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..399) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return Response(code, responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
