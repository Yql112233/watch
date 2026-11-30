package com.carctrl.assistant.entity

/**
 * JNI compatibility type recovered from the authorized original APK.
 * Field and method names intentionally match its native callback contract.
 */
class CarInfo {
    @JvmField var valid: Boolean = false
    @JvmField var data_json: String = ""
    @JvmField var active: Boolean = false
    @JvmField var auth: Boolean = false
    @JvmField var engine: String = ""
    @JvmField var plateNo: String = ""
    @JvmField var odometer: Double = 0.0
    @JvmField var batteryCapacity: Double = 0.0
    @JvmField var batteryVoltage: Double = 0.0
    @JvmField var fuelLevel: Double = 0.0
    @JvmField var distanceToEmpty: Double = 0.0
    @JvmField var exteriorTemp: Double = 0.0
    @JvmField var interiorTemp: Double = 0.0
    @JvmField var longitude: Double = 0.0
    @JvmField var latitude: Double = 0.0
    @JvmField var aveFuelConsumption: Double = 0.0
    @JvmField var avgSpeed: Double = 0.0
    @JvmField var doorLockStatusDriver: Int = 0
    @JvmField var doorLockStatusDriverRear: Int = 0
    @JvmField var doorLockStatusPassenger: Int = 0
    @JvmField var doorLockStatusPassengerRear: Int = 0
    @JvmField var doorOpenStatusDriver: Int = 0
    @JvmField var doorOpenStatusDriverRear: Int = 0
    @JvmField var doorOpenStatusPassenger: Int = 0
    @JvmField var doorOpenStatusPassengerRear: Int = 0
    @JvmField var sunroofOpenStatus: Int = 0
    @JvmField var time: Boolean = false
    @JvmField var tyreStatusDriver: Double = 0.0
    @JvmField var tyreStatusDriverRear: Double = 0.0
    @JvmField var tyreStatusPassenger: Double = 0.0
    @JvmField var tyreStatusPassengerRear: Double = 0.0
    @JvmField var trunkOpenStatus: Int = 0
    @JvmField var winStatusDriver: Int = 0
    @JvmField var winStatusDriverRear: Int = 0
    @JvmField var winStatusPassenger: Int = 0
    @JvmField var winStatusPassengerRear: Int = 0

    fun isValid(): Boolean = valid
    fun getDataJson(): String = data_json
}
