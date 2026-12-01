package com.geely.watch.nativebridge

import android.os.Build

/**
 * Loads the ARM64 JNI library packaged inside this application.
 * The library is bundled at build time; users never need to select or import another APK.
 */
object NativeLibraryLoader {
    @Volatile private var loaded = false

    @Synchronized
    fun loadBundled(): Boolean {
        if (loaded) return true
        check(Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "当前设备不是 ARM64，内置原生模块只包含 arm64-v8a"
        }
        return try {
            System.loadLibrary("vehicle_native")
            loaded = true
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        }
    }

    fun isLoaded(): Boolean = loaded
}
