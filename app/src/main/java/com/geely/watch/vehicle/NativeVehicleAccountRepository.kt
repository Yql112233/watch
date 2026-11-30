package com.geely.watch.vehicle

import com.geely.watch.nativebridge.NativeMidBridgeClient
import com.carctrl.assistant.entity.CarInfo
import org.json.JSONArray
import org.json.JSONObject

/**
 * Uses the already-authorized native MidBridge car-list call. The native module
 * owns its session and request signing; this adapter never logs tokens or VINs.
 */
class NativeVehicleAccountRepository(
    private val clientProvider: () -> NativeMidBridgeClient?
) : VehicleAccountRepository {
    override suspend fun loadVehicles(accessToken: String): AccountVehicleResult {
        val client = clientProvider() ?: return AccountVehicleResult.NotConfigured
        return try {
            val result = client.carList()
            val root = decodeNativeJson(result.value) ?: return AccountVehicleResult.NoVehicles
            val list = when (root) {
                is JSONArray -> root
                is JSONObject -> sequenceOf("vehicles", "cars", "list", "data")
                    .mapNotNull { key -> root.optJSONArray(key) }
                    .firstOrNull() ?: JSONArray().put(root)
                else -> JSONArray()
            }
            val vehicles = buildList {
                for (index in 0 until list.length()) {
                    val item = list.optJSONObject(index) ?: continue
                    val vin = first(item, "vin", "vehicleVin", "VIN")
                    val id = first(item, "vehicleId", "id").ifBlank { vin }
                    if (vin.isBlank() || id.isBlank()) continue
                    val name = first(item, "displayName", "vehicleName", "name")
                        .ifBlank { "吉利车辆" }
                    val series = first(item, "seriesCode", "vehicleSeries").takeIf { it.isNotBlank() }
                    add(
                        AccountVehicle(
                            vehicleId = id,
                            displayName = name,
                            seriesCode = series,
                            maskedVin = maskVin(vin),
                            verifiedCommands = nativeCommands,
                            vin = vin
                        )
                    )
                }
            }
            if (vehicles.isEmpty()) AccountVehicleResult.NoVehicles
            else AccountVehicleResult.Loaded(vehicles)
        } catch (error: Throwable) {
            AccountVehicleResult.Failed(error.message ?: "读取车辆列表失败")
        }
    }


    private fun decodeNativeJson(value: Any?): Any? = when (value) {
        null -> null
        is JSONObject -> value
        is JSONArray -> value
        is CarInfo -> decodeNativeJson(value.data_json)
        is String -> {
            val raw = value.trim()
            if (raw.isBlank()) null
            else runCatching {
                when (raw.first()) {
                    '[' -> JSONArray(raw)
                    '{' -> JSONObject(raw)
                    else -> null
                }
            }.getOrNull()
        }
        is Iterable<*> -> JSONArray().apply {
            value.forEach { item ->
                when (val decoded = decodeNativeJson(item)) {
                    is JSONObject -> put(decoded)
                    is JSONArray -> put(decoded)
                }
            }
        }
        else -> runCatching {
            val getter = value.javaClass.methods.firstOrNull {
                it.name == "getDataJson" && it.parameterCount == 0
            } ?: return@runCatching null
            decodeNativeJson(getter.invoke(value))
        }.getOrNull()
    }

    private fun first(json: JSONObject, vararg keys: String): String {
        for (key in keys) {
            val value = json.optString(key).trim()
            if (value.isNotBlank() && value != "null") return value
        }
        return ""
    }

    private fun maskVin(vin: String): String =
        if (vin.length >= 8) vin.take(3) + "••••••" + vin.takeLast(4) else "••••"

    private companion object {
        val nativeCommands = setOf(
            VehicleCommand.LOCK,
            VehicleCommand.UNLOCK,
            VehicleCommand.REMOTE_START,
            VehicleCommand.AIR_CONDITIONING_ON,
            VehicleCommand.AIR_CONDITIONING_OFF,
            VehicleCommand.SEAT_HEATING_ON,
            VehicleCommand.SEAT_HEATING_OFF,
            VehicleCommand.FIND_VEHICLE,
            VehicleCommand.TRUNK_OPEN,
            VehicleCommand.WINDOWS_CLOSE,
            VehicleCommand.WINDOWS_VENT,
            VehicleCommand.WINDOWS_OPEN
        )
    }
}
