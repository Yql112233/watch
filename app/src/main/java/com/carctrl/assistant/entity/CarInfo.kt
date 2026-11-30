package com.carctrl.assistant.entity

import android.os.Parcel
import android.os.Parcelable

/**
 * JNI/Parcelable compatibility model recovered from the user's authorized APK.
 * Public field names and JVM getter descriptors mirror the original model.
 */
class CarInfo : Parcelable {
    @JvmField var valid: Boolean = false
    @JvmField var data_json: String = ""
    @JvmField var active: Boolean = false
    @JvmField var auth: Boolean = false
    @JvmField var engine: String = ""
    @JvmField var kEngineOff: String = ""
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

    constructor()

    private constructor(parcel: Parcel) {
        valid = parcel.readByte().toInt() != 0
        data_json = parcel.readString().orEmpty()
        active = parcel.readByte().toInt() != 0
        auth = parcel.readByte().toInt() != 0
        engine = parcel.readString().orEmpty()
        kEngineOff = parcel.readString().orEmpty()
        plateNo = parcel.readString().orEmpty()
        odometer = parcel.readDouble()
        batteryCapacity = parcel.readDouble()
        batteryVoltage = parcel.readDouble()
        fuelLevel = parcel.readDouble()
        distanceToEmpty = parcel.readDouble()
        exteriorTemp = parcel.readDouble()
        interiorTemp = parcel.readDouble()
        longitude = parcel.readDouble()
        latitude = parcel.readDouble()
        aveFuelConsumption = parcel.readDouble()
        avgSpeed = parcel.readDouble()
        doorLockStatusDriver = parcel.readInt()
        doorLockStatusDriverRear = parcel.readInt()
        doorLockStatusPassenger = parcel.readInt()
        doorLockStatusPassengerRear = parcel.readInt()
        doorOpenStatusDriver = parcel.readInt()
        doorOpenStatusDriverRear = parcel.readInt()
        doorOpenStatusPassenger = parcel.readInt()
        doorOpenStatusPassengerRear = parcel.readInt()
        sunroofOpenStatus = parcel.readInt()
        time = parcel.readByte().toInt() != 0
        tyreStatusDriver = parcel.readDouble()
        tyreStatusDriverRear = parcel.readDouble()
        tyreStatusPassenger = parcel.readDouble()
        tyreStatusPassengerRear = parcel.readDouble()
        trunkOpenStatus = parcel.readInt()
        winStatusDriver = parcel.readInt()
        winStatusDriverRear = parcel.readInt()
        winStatusPassenger = parcel.readInt()
        winStatusPassengerRear = parcel.readInt()
    }

    fun isValid(): Boolean = valid
    fun isActive(): Boolean = active
    fun isAuth(): Boolean = auth
    fun isTime(): Boolean = time
    fun getDataJson(): String = data_json
    fun getEngine(): String = engine
    fun getPlateNo(): String = plateNo
    fun getOdometer(): Double = odometer
    fun getBatteryCapacity(): Double = batteryCapacity
    fun getBatteryVoltage(): Double = batteryVoltage
    fun getFuelLevel(): Double = fuelLevel
    fun getDistanceToEmpty(): Double = distanceToEmpty
    fun getExteriorTemp(): Double = exteriorTemp
    fun getInteriorTemp(): Double = interiorTemp
    fun getLongitude(): Double = longitude
    fun getLatitude(): Double = latitude
    fun getAveFuelConsumption(): Double = aveFuelConsumption
    fun getAvgSpeed(): Double = avgSpeed
    fun getDoorLockStatusDriver(): Int = doorLockStatusDriver
    fun getDoorLockStatusDriverRear(): Int = doorLockStatusDriverRear
    fun getDoorLockStatusPassenger(): Int = doorLockStatusPassenger
    fun getDoorLockStatusPassengerRear(): Int = doorLockStatusPassengerRear
    fun getDoorOpenStatusDriver(): Int = doorOpenStatusDriver
    fun getDoorOpenStatusDriverRear(): Int = doorOpenStatusDriverRear
    fun getDoorOpenStatusPassenger(): Int = doorOpenStatusPassenger
    fun getDoorOpenStatusPassengerRear(): Int = doorOpenStatusPassengerRear
    fun getSunroofOpenStatus(): Int = sunroofOpenStatus
    fun getTrunkOpenStatus(): Int = trunkOpenStatus
    fun getTyreStatusDriver(): Double = tyreStatusDriver
    fun getTyreStatusDriverRear(): Double = tyreStatusDriverRear
    fun getTyreStatusPassenger(): Double = tyreStatusPassenger
    fun getTyreStatusPassengerRear(): Double = tyreStatusPassengerRear
    fun getWinStatusDriver(): Int = winStatusDriver
    fun getWinStatusDriverRear(): Int = winStatusDriverRear
    fun getWinStatusPassenger(): Int = winStatusPassenger
    fun getWinStatusPassengerRear(): Int = winStatusPassengerRear

    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeByte(if (valid) 1 else 0)
        dest.writeString(data_json)
        dest.writeByte(if (active) 1 else 0)
        dest.writeByte(if (auth) 1 else 0)
        dest.writeString(engine)
        dest.writeString(kEngineOff)
        dest.writeString(plateNo)
        dest.writeDouble(odometer)
        dest.writeDouble(batteryCapacity)
        dest.writeDouble(batteryVoltage)
        dest.writeDouble(fuelLevel)
        dest.writeDouble(distanceToEmpty)
        dest.writeDouble(exteriorTemp)
        dest.writeDouble(interiorTemp)
        dest.writeDouble(longitude)
        dest.writeDouble(latitude)
        dest.writeDouble(aveFuelConsumption)
        dest.writeDouble(avgSpeed)
        dest.writeInt(doorLockStatusDriver)
        dest.writeInt(doorLockStatusDriverRear)
        dest.writeInt(doorLockStatusPassenger)
        dest.writeInt(doorLockStatusPassengerRear)
        dest.writeInt(doorOpenStatusDriver)
        dest.writeInt(doorOpenStatusDriverRear)
        dest.writeInt(doorOpenStatusPassenger)
        dest.writeInt(doorOpenStatusPassengerRear)
        dest.writeInt(sunroofOpenStatus)
        dest.writeByte(if (time) 1 else 0)
        dest.writeDouble(tyreStatusDriver)
        dest.writeDouble(tyreStatusDriverRear)
        dest.writeDouble(tyreStatusPassenger)
        dest.writeDouble(tyreStatusPassengerRear)
        dest.writeInt(trunkOpenStatus)
        dest.writeInt(winStatusDriver)
        dest.writeInt(winStatusDriverRear)
        dest.writeInt(winStatusPassenger)
        dest.writeInt(winStatusPassengerRear)
    }

    companion object {
        @JvmField val CREATOR: Parcelable.Creator<CarInfo> = object : Parcelable.Creator<CarInfo> {
            override fun createFromParcel(source: Parcel): CarInfo = CarInfo(source)
            override fun newArray(size: Int): Array<CarInfo?> = arrayOfNulls(size)
        }
    }
}
