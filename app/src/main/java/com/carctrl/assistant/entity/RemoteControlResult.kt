package com.carctrl.assistant.entity

import android.os.Parcel
import android.os.Parcelable

/** JNI/Parcelable compatibility model recovered from the user's authorized APK. */
class RemoteControlResult : Parcelable {
    @JvmField var success: Boolean = false
    @JvmField var pending: Boolean = false
    @JvmField var message: String = ""

    constructor()

    constructor(success: Boolean, message: String) {
        this.success = success
        this.message = message
    }

    private constructor(parcel: Parcel) {
        success = parcel.readByte().toInt() != 0
        pending = parcel.readByte().toInt() != 0
        message = parcel.readString().orEmpty()
    }

    fun isSuccess(): Boolean = success
    fun isPending(): Boolean = pending
    fun getMessage(): String = message
    fun setSuccess(value: Boolean) { success = value }
    fun setPending(value: Boolean) { pending = value }
    fun setMessage(value: String) { message = value }

    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeByte(if (success) 1 else 0)
        dest.writeByte(if (pending) 1 else 0)
        dest.writeString(message)
    }

    companion object {
        @JvmField val CREATOR: Parcelable.Creator<RemoteControlResult> =
            object : Parcelable.Creator<RemoteControlResult> {
                override fun createFromParcel(source: Parcel): RemoteControlResult = RemoteControlResult(source)
                override fun newArray(size: Int): Array<RemoteControlResult?> = arrayOfNulls(size)
            }
    }
}
