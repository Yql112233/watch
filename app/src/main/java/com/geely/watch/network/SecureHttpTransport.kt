package com.geely.watch.network

import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/** Minimal HTTPS transport with platform TLS validation and bounded timeouts. */
class SecureHttpTransport(
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 15_000
) {
    data class Response(val statusCode: Int, val body: String)

    fun postJson(url: String, headers: Map<String, String>, body: String): Response {
        require(url.startsWith("https://", ignoreCase = true)) { "仅允许 HTTPS 请求" }
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) ->
                require(name.isNotBlank() && value.isNotBlank())
                setRequestProperty(name, value)
            }
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..399) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return Response(code, responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
