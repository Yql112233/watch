package com.geely.watch.vehicle

import org.json.JSONObject
import java.util.UUID

/**
 * Request shape transcribed from the supplied static protocol notes.
 * This is a builder only: it does not send requests and does not claim that
 * the sample series/commands are valid for another model or region.
 */
data class GeelyTspRequest(
    val url: String,
    val headers: Map<String, String>,
    val body: String
)

interface GeelyRequestSigner {
    /** Return the server-required signature for the exact canonical request. */
    fun sign(method: String, url: String, headers: Map<String, String>, body: String): String?
}

/** Safe default until the official signing specification/key provisioning is available. */
class DisabledGeelyRequestSigner : GeelyRequestSigner {
    override fun sign(method: String, url: String, headers: Map<String, String>, body: String): String? = null
}

class GeelyTspRequestBuilder(
    private val signer: GeelyRequestSigner = DisabledGeelyRequestSigner()
) {
    fun buildControl(
        host: String,
        accessToken: String,
        serviceId: String,
        command: String,
        serviceParameters: JSONObject,
        duration: Int,
        appVersion: String,
        deviceId: String,
        vehicleIdentifier: String,
        vehicleSeries: String
    ): GeelyTspRequest? {
        if (!host.startsWith("https://") || accessToken.isBlank() || serviceId.isBlank() ||
            command.isBlank() || appVersion.isBlank() || deviceId.isBlank() ||
            vehicleIdentifier.isBlank() || vehicleSeries.isBlank() || duration < 0) return null

        val url = host.trimEnd('/') + "/ms-remote-control/api/v1.0/remoteControl/control"
        val nonce = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis().toString()
        val body = JSONObject()
            .put("serviceId", serviceId)
            .put("command", command)
            .put("setting", JSONObject().put("serviceParameters", serviceParameters))
            .put("operationScheduling", JSONObject().put("duration", duration))
            .toString()
        val headers = linkedMapOf(
            "authorization" to accessToken,
            "x-api-signature-nonce" to nonce,
            "x-api-signature-version" to "2.1",
            "x-app-id" to "GEELYCNCH001M0001",
            "x-app-version" to appVersion,
            "x-device-id" to deviceId,
            "x-timestamp" to timestamp,
            "x-tsp-platform" to "3",
            "x-vehicle-identifier" to vehicleIdentifier,
            "x-vehicle-series" to vehicleSeries
        )
        val signature = signer.sign("POST", url, headers, body) ?: return null
        headers["x-signature"] = signature
        return GeelyTspRequest(url, headers, body)
    }

    fun operationResultUrl(host: String, sessionId: String): String? {
        if (!host.startsWith("https://") || sessionId.isBlank()) return null
        return host.trimEnd('/') +
            "/ms-remote-control/api/v1.0/remoteControl/queryProcessResult?sessionId=" +
            java.net.URLEncoder.encode(sessionId, Charsets.UTF_8.name())
    }
}
