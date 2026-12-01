package com.geely.watch.vehicle

import com.carctrl.assistant.entity.CarInfo
import com.carctrl.assistant.entity.RemoteControlResult
import com.geely.watch.nativebridge.NativeMidBridgeClient
import org.json.JSONObject

/**
 * Uses command names and default values confirmed in the supplied APK UI; exact vehicle compatibility still requires testing.
 * Every action is still gated by MainActivity's explicit confirmation dialog.
 */
class NativeVehicleControlRepository(
    private val clientProvider: () -> NativeMidBridgeClient?
) : VehicleControlRepository {
    override suspend fun execute(
        profile: VehicleProfile,
        command: VehicleCommand,
        accessToken: String
    ): VehicleOperationResult {
        val client = clientProvider()
            ?: return VehicleOperationResult(VehicleOperationState.NOT_CONFIGURED, "原生车控模块未初始化")
        val vin = profile.vin?.takeIf { it.isNotBlank() }
            ?: return VehicleOperationResult(VehicleOperationState.FAILED, "车辆 VIN 缺失，未发送请求")
        return try {
            check(client.selectVehicle(vin)) { "原生模块未能选中当前车辆，未发送车控请求" }
            // These are the exact MidBridge action tokens used by the supplied standalone APK's
            // MidBridgePlugin wrappers (DEX), not the UI-facing VehicleBridge method names.
            // Argument order is temp/time for aircon_on and position/time/level for seat_start.
            val (action, a, b, c) = when (command) {
                VehicleCommand.LOCK -> Args("lock")
                VehicleCommand.UNLOCK -> Args("unlock")
                VehicleCommand.REMOTE_START -> Args("engine_start")
                VehicleCommand.AIR_CONDITIONING_ON -> Args("aircon_on", 24, 10)
                VehicleCommand.AIR_CONDITIONING_OFF -> Args("aircon_off")
                VehicleCommand.SEAT_HEATING_ON -> Args("seat_start", 5, 10, 2)
                VehicleCommand.SEAT_HEATING_OFF -> Args("seat_stop", 5)
                VehicleCommand.FIND_VEHICLE -> Args("find_car")
                VehicleCommand.TRUNK_OPEN -> Args("trunk_open")
                VehicleCommand.WINDOWS_CLOSE -> Args("window_close")
                // The source APK implements "透气" as window_open with its third flag set to 1.
                VehicleCommand.WINDOWS_VENT -> Args("window_open", 0, 0, 1)
                VehicleCommand.WINDOWS_OPEN -> Args("window_open")
                VehicleCommand.QUERY_STATUS ->
                    return queryStatus(profile, accessToken)
            }
            val nativeResult = client.control(action, a, b, c).value
            when (nativeResult) {
                is RemoteControlResult -> when {
                    nativeResult.isPending() -> VehicleOperationResult(
                        VehicleOperationState.PROCESSING,
                        nativeResult.getMessage().ifBlank { "吉利云端正在处理指令" }
                    )
                    nativeResult.isSuccess() -> VehicleOperationResult(
                        VehicleOperationState.SUCCEEDED,
                        nativeResult.getMessage().ifBlank { "车辆已确认执行指令" }
                    )
                    else -> VehicleOperationResult(
                        VehicleOperationState.FAILED,
                        nativeResult.getMessage().ifBlank { "吉利云端未确认指令成功" }
                    )
                }
                is String -> parseControlResult(nativeResult)
                else -> VehicleOperationResult(
                    VehicleOperationState.FAILED,
                    "原生模块返回了无法识别的车控结果"
                )
            }
        } catch (error: Throwable) {
            VehicleOperationResult(VehicleOperationState.FAILED, error.message ?: "车控请求失败")
        }
    }

    override suspend fun queryStatus(
        profile: VehicleProfile,
        accessToken: String
    ): VehicleOperationResult {
        val client = clientProvider()
            ?: return VehicleOperationResult(VehicleOperationState.NOT_CONFIGURED, "原生车控模块未初始化")
        val vin = profile.vin?.takeIf { it.isNotBlank() }
            ?: return VehicleOperationResult(VehicleOperationState.FAILED, "车辆 VIN 缺失")
        return try {
            check(client.selectVehicle(vin)) { "原生模块未能选中当前车辆" }
            val rawValue = client.carInfoRaw().value
            val raw = when (rawValue) {
                is CarInfo -> rawValue.data_json
                is JSONObject -> rawValue.toString()
                is String -> rawValue
                else -> rawValue?.javaClass?.methods?.firstOrNull { it.name == "getDataJson" && it.parameterCount == 0 }
                    ?.let { runCatching { it.invoke(rawValue)?.toString() }.getOrNull() }.orEmpty()
            }
            val json = JSONObject(raw)
            val snapshot = VehicleSnapshot(
                batteryPercent = json.optIntOrNull("stateOfCharge", "batteryPercent", "soc"),
                engineRunning = json.optBooleanOrNull("engineRunning", "engineStatus"),
                updatedAtEpochMillis = System.currentTimeMillis()
            )
            VehicleOperationResult(
                VehicleOperationState.SUCCEEDED,
                "已从吉利中台读取车辆原始状态",
                snapshot = snapshot
            )
        } catch (error: Throwable) {
            VehicleOperationResult(VehicleOperationState.FAILED, error.message ?: "读取车辆状态失败")
        }
    }

    override suspend fun queryOperation(
        profile: VehicleProfile,
        operationId: String,
        accessToken: String
    ): VehicleOperationResult = VehicleOperationResult(
        VehicleOperationState.NOT_CONFIGURED,
        "原生模块未提供独立任务轮询入口"
    )

    private fun parseControlResult(raw: String): VehicleOperationResult = try {
        val json = JSONObject(raw)
        when {
            json.optBoolean("pending") -> VehicleOperationResult(
                VehicleOperationState.PROCESSING,
                json.optString("message").ifBlank { "吉利云端正在处理指令" }
            )
            json.optBoolean("success") -> VehicleOperationResult(
                VehicleOperationState.SUCCEEDED,
                json.optString("message").ifBlank { "车辆已确认执行指令" }
            )
            else -> VehicleOperationResult(
                VehicleOperationState.FAILED,
                json.optString("message").ifBlank { "吉利云端未确认指令成功" }
            )
        }
    } catch (_: Exception) {
        VehicleOperationResult(VehicleOperationState.FAILED, "车控结果格式无法识别")
    }

    private data class Args(val action: String, val a: Int = 0, val b: Int = 0, val c: Int = 0)

    private fun JSONObject.optIntOrNull(vararg keys: String): Int? {
        for (key in keys) if (has(key) && !isNull(key)) return optInt(key)
        return null
    }

    private fun JSONObject.optBooleanOrNull(vararg keys: String): Boolean? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            val value = opt(key)
            return when (value) {
                is Boolean -> value
                is Number -> value.toInt() != 0
                is String -> value.equals("true", true) || value == "1" || value.equals("running", true)
                else -> null
            }
        }
        return null
    }
}
