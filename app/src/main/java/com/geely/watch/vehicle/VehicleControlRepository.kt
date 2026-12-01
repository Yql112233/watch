package com.geely.watch.vehicle

/**
 * Vehicle-control boundary. A transport implementation must be added only
 * after the vehicle-specific API contract and signing rules are verified.
 */
enum class VehicleCommand {
    LOCK,
    UNLOCK,
    REMOTE_START,
    AIR_CONDITIONING_ON,
    AIR_CONDITIONING_OFF,
    SEAT_HEATING_ON,
    SEAT_HEATING_OFF,
    FIND_VEHICLE,
    TRUNK_OPEN,
    WINDOWS_CLOSE,
    WINDOWS_VENT,
    WINDOWS_OPEN,
    QUERY_STATUS
}

enum class VehicleOperationState {
    NOT_CONFIGURED,
    UNSUPPORTED_FOR_VEHICLE,
    REJECTED,
    ACCEPTED,
    PROCESSING,
    SUCCEEDED,
    FAILED,
    TIMED_OUT
}

data class VehicleProfile(
    /** Opaque ID returned by the signed-in account's vehicle list. */
    val vehicleId: String? = null,
    val displayName: String,
    val seriesCode: String?,
    /** Commands explicitly verified for this exact vehicle/API combination. */
    val verifiedCommands: Set<VehicleCommand> = emptySet(),
    /** Full VIN is used only for the native vehicle-selection call. */
    val vin: String? = null
) {
    fun supports(command: VehicleCommand): Boolean =
        command in verifiedCommands
}

data class VehicleSnapshot(
    val online: Boolean? = null,
    val locked: Boolean? = null,
    val engineRunning: Boolean? = null,
    val batteryPercent: Int? = null,
    val updatedAtEpochMillis: Long? = null
)

data class VehicleOperationResult(
    val state: VehicleOperationState,
    val message: String,
    /** Opaque server operation/session ID; never treat ACCEPTED as success. */
    val operationId: String? = null,
    val snapshot: VehicleSnapshot? = null
)

/**
 * Implementations must:
 * - use an approved, documented transport and signing implementation;
 * - verify the profile and command capability before sending;
 * - never log access tokens, VINs, signatures, or request secrets;
 * - poll the server operation result before reporting SUCCEEDED/FAILED.
 */
interface VehicleControlRepository {
    suspend fun execute(
        profile: VehicleProfile,
        command: VehicleCommand,
        accessToken: String
    ): VehicleOperationResult

    suspend fun queryStatus(
        profile: VehicleProfile,
        accessToken: String
    ): VehicleOperationResult

    suspend fun queryOperation(
        profile: VehicleProfile,
        operationId: String,
        accessToken: String
    ): VehicleOperationResult
}

/** Safe placeholder: no HTTP calls and no vehicle commands are sent. */
class UnavailableVehicleControlRepository : VehicleControlRepository {
    override suspend fun execute(
        profile: VehicleProfile,
        command: VehicleCommand,
        accessToken: String
    ): VehicleOperationResult {
        if (!profile.supports(command)) {
            return VehicleOperationResult(
                VehicleOperationState.UNSUPPORTED_FOR_VEHICLE,
                "该车型的此项指令尚未验证，未发送请求"
            )
        }
        return VehicleOperationResult(
            VehicleOperationState.NOT_CONFIGURED,
            "车控服务尚未配置，未发送请求"
        )
    }

    override suspend fun queryStatus(
        profile: VehicleProfile,
        accessToken: String
    ): VehicleOperationResult = VehicleOperationResult(
        VehicleOperationState.NOT_CONFIGURED,
        "车辆状态接口尚未配置"
    )

    override suspend fun queryOperation(
        profile: VehicleProfile,
        operationId: String,
        accessToken: String
    ): VehicleOperationResult = VehicleOperationResult(
        VehicleOperationState.NOT_CONFIGURED,
        "云端任务查询接口尚未配置"
    )
}
