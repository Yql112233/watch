package com.geely.watch.vehicle

/**
 * Centralized confirmation policy for vehicle commands.
 *
 * Read-only status queries do not require confirmation. Every command that can
 * change vehicle state must pass through the confirmation dialog.
 */
object VehicleCommandConfirmation {
    fun requiresConfirmation(command: VehicleCommand): Boolean =
        command != VehicleCommand.QUERY_STATUS

    fun displayName(command: VehicleCommand): String = when (command) {
        VehicleCommand.LOCK -> "锁车"
        VehicleCommand.UNLOCK -> "解锁"
        VehicleCommand.REMOTE_START -> "远程启动"
        VehicleCommand.AIR_CONDITIONING_ON -> "开启空调"
        VehicleCommand.AIR_CONDITIONING_OFF -> "关闭空调"
        VehicleCommand.SEAT_HEATING_ON -> "开启座椅加热"
        VehicleCommand.SEAT_HEATING_OFF -> "关闭座椅加热"
        VehicleCommand.FIND_VEHICLE -> "寻车"
        VehicleCommand.TRUNK_OPEN -> "打开后备箱"
        VehicleCommand.WINDOWS_CLOSE -> "关闭车窗"
        VehicleCommand.WINDOWS_VENT -> "车窗透气"
        VehicleCommand.WINDOWS_OPEN -> "打开车窗"
        VehicleCommand.QUERY_STATUS -> "查询车辆状态"
    }

    fun warning(command: VehicleCommand): String = when (command) {
        VehicleCommand.UNLOCK ->
            "注意：车辆解锁后可能允许他人进入。"
        VehicleCommand.REMOTE_START ->
            "注意：请确认车辆所在环境适合远程启动，并遵守当地法规。"
        VehicleCommand.WINDOWS_OPEN, VehicleCommand.WINDOWS_VENT ->
            "注意：车窗打开后请确认车辆及车内物品安全。"
        VehicleCommand.TRUNK_OPEN ->
            "注意：请确认车辆后方及周围环境安全。"
        else -> ""
    }
}
