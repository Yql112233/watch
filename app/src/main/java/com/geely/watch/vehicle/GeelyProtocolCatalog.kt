package com.geely.watch.vehicle

/**
 * Protocol catalogue transcribed from the previously supplied static export.
 *
 * Source scope: 2023 Geely Xingrui, static APK analysis (not a live capture).
 * This catalogue describes request shapes only. It does NOT establish support
 * for a different vehicle, supply authentication, or implement request signing.
 */
data class GeelyServiceParameter(val key: String, val value: String)

data class GeelyControlSpec(
    val serviceId: String,
    val command: String,
    val parameters: List<GeelyServiceParameter> = emptyList(),
    val duration: Int? = null
)

object GeelyProtocolCatalog {
    const val DEFAULT_TSP_HOST = "https://gric-g-api.geely.com"
    const val CONTROL_PATH = "/ms-remote-control/api/v1.0/remoteControl/control"
    const val QUERY_PATH = "/ms-remote-control/api/v1.0/remoteControl/queryProcessResult"

    /**
     * Static-export mappings only. Callers must separately check the selected
     * vehicle's server-verified capabilities before using a mapping.
     * Seat heating is intentionally omitted because the exported operation
     * requires left/right and level parameters absent from the current UI model.
     */
    fun spec(command: VehicleCommand): GeelyControlSpec? = when (command) {
        VehicleCommand.LOCK -> GeelyControlSpec(
            "RDL", "start", listOf(GeelyServiceParameter("door", "all"))
        )
        VehicleCommand.UNLOCK -> GeelyControlSpec(
            "RDU", "start", listOf(GeelyServiceParameter("door", "all"))
        )
        VehicleCommand.REMOTE_START -> GeelyControlSpec(
            "RES", "start", listOf(GeelyServiceParameter("engStrtType", "1")), 10
        )
        VehicleCommand.AIR_CONDITIONING_ON -> GeelyControlSpec(
            "RCE", "start",
            listOf(
                GeelyServiceParameter("rce.conditioner", "1"),
                GeelyServiceParameter("rce.temp", "22")
            ), 60
        )
        VehicleCommand.AIR_CONDITIONING_OFF -> GeelyControlSpec(
            "RCE", "stop", listOf(GeelyServiceParameter("rce.conditioner", "1"))
        )
        VehicleCommand.FIND_VEHICLE -> GeelyControlSpec(
            "RHL", "", listOf(GeelyServiceParameter("rhl", "horn-light-flash"))
        )
        VehicleCommand.TRUNK_OPEN -> GeelyControlSpec(
            "RTU", "start", listOf(GeelyServiceParameter("target", "trunk"))
        )
        VehicleCommand.WINDOWS_CLOSE -> GeelyControlSpec(
            "RWS", "stop", listOf(GeelyServiceParameter("target", "window"))
        )
        VehicleCommand.WINDOWS_VENT -> GeelyControlSpec(
            "RWS", "start",
            listOf(
                GeelyServiceParameter("target", "window"),
                GeelyServiceParameter("rws.position", "10")
            )
        )
        VehicleCommand.WINDOWS_OPEN -> GeelyControlSpec(
            "RWS", "start", listOf(GeelyServiceParameter("target", "window"))
        )
        VehicleCommand.SEAT_HEATING_ON,
        VehicleCommand.SEAT_HEATING_OFF,
        VehicleCommand.QUERY_STATUS -> null
    }

    fun queryUrl(baseUrl: String, sessionId: String): String {
        require(sessionId.isNotBlank()) { "sessionId must not be blank" }
        val encoded = java.net.URLEncoder.encode(sessionId, Charsets.UTF_8.name())
        return baseUrl.trimEnd('/') + QUERY_PATH + "?sessionId=" + encoded
    }

    fun controlUrl(baseUrl: String): String =
        baseUrl.trimEnd('/') + CONTROL_PATH
}

/**
 * Signature generation is deliberately an injected dependency. There is no
 * guessed/default signer: without the authorized implementation, no request
 * can be authenticated or sent.
 */
fun interface GeelyRequestSigner {
    fun signedHeaders(
        method: String,
        url: String,
        headers: Map<String, String>,
        body: String
    ): Map<String, String>
}
