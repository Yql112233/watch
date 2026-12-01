package com.carctrl.assistant

import android.content.Context

/**
 * JNI compatibility surface recovered from the user-authorized Car Control Assistant APK.
 * Keep this package/class and native method descriptors unchanged: the ARM64 library exports
 * symbols bound to this exact class name.
 */
class LibVehicleNative {
    interface INativeCallback {
        fun callback(callbackId: Int, value: Any?)
    }

    external fun midInitialize(context: Context): Boolean
    external fun midCaptchaUrlSync(data: String): String
    external fun midCaptchaValidateAsync(callbackId: Int, payloadJson: String): Boolean
    external fun midLoginAsync(callbackId: Int, account: String, password: String, certifyId: String): Boolean
    external fun midPlanSync(): String
    external fun midRenewAsync(callbackId: Int): Boolean
    external fun midRestoreSession(sessionText: String): Boolean
    external fun midCarListAsync(callbackId: Int): Boolean
    external fun midSelectVehicle(vin: String): Boolean
    external fun midSelectedVinSync(): String
    external fun midCarInfoAsync(callbackId: Int): Boolean
    external fun midCarInfoRawAsync(callbackId: Int): Boolean
    external fun midControlAsync(callbackId: Int, action: String, arg1: Int, arg2: Int, arg3: Int): Boolean
    external fun midSessionTextSync(): String
    external fun registerCallback(callbackId: Int, callback: INativeCallback): Boolean
}
