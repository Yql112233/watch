package com.geely.watch.vehicle

/**
 * Loads vehicles already associated with the authenticated Geely account.
 *
 * A production implementation must use an authorized account-vehicle endpoint
 * and map its response into these models. It must not guess a vehicle from the
 * account, a hardcoded trim, or a locally supplied VIN.
 */
data class AccountVehicle(
    /** Opaque server vehicle identifier; do not display or log it. */
    val vehicleId: String,
    val displayName: String,
    /** Server-provided series code, if available. */
    val seriesCode: String?,
    /** Masked VIN only; the full VIN must never appear in UI or logs. */
    val maskedVin: String? = null,
    /** Commands verified for this vehicle and this API contract only. */
    val verifiedCommands: Set<VehicleCommand> = emptySet(),
    /** Full VIN retained only in memory for native vehicle selection; never display or log it. */
    val vin: String = ""
) {
    fun toProfile(): VehicleProfile = VehicleProfile(
        vehicleId = vehicleId,
        displayName = displayName,
        seriesCode = seriesCode,
        verifiedCommands = verifiedCommands,
        vin = vin
    )
}

sealed class AccountVehicleResult {
    object NotConfigured : AccountVehicleResult()
    object NotAuthenticated : AccountVehicleResult()
    object NoVehicles : AccountVehicleResult()
    data class Loaded(val vehicles: List<AccountVehicle>) : AccountVehicleResult()
    data class Failed(val message: String) : AccountVehicleResult()
}

/**
 * Account-scoped vehicle discovery. The caller supplies the authenticated
 * access token; implementations must never log it or return it in errors.
 */
interface VehicleAccountRepository {
    suspend fun loadVehicles(accessToken: String): AccountVehicleResult
}

/** Safe placeholder: does not contact Geely or fabricate a vehicle list. */
class UnavailableVehicleAccountRepository : VehicleAccountRepository {
    override suspend fun loadVehicles(accessToken: String): AccountVehicleResult =
        AccountVehicleResult.NotConfigured
}
