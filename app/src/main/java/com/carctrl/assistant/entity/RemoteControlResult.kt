package com.carctrl.assistant.entity

/**
 * JNI compatibility type recovered from the authorized original APK.
 * Keep the constructor and accessors used by the native library unchanged.
 */
class RemoteControlResult {
    @JvmField var success: Boolean = false
    @JvmField var pending: Boolean = false
    @JvmField var message: String = ""

    constructor()

    constructor(success: Boolean, message: String) {
        this.success = success
        this.message = message
    }

    fun isSuccess(): Boolean = success
    fun isPending(): Boolean = pending
    fun getMessage(): String = message
    fun setSuccess(value: Boolean) { success = value }
    fun setPending(value: Boolean) { pending = value }
    fun setMessage(value: String) { message = value }
}
