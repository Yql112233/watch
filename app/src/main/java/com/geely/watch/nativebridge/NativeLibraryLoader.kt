package com.geely.watch.nativebridge

import android.content.Context
import android.os.Build
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Loads the ARM64 JNI library from a user-selected, locally held source APK.
 * No network download, certificate bypass, or package-private storage access is used.
 */
object NativeLibraryLoader {
    @Volatile private var loaded = false

    @Synchronized
    fun extractAndLoad(context: Context, sourceApk: InputStream) {
        if (loaded) return
        check(Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "当前设备不是 ARM64，源模块只包含 arm64-v8a"
        }

        val destination = File(context.noBackupFilesDir, "native/libvehicle_native.so")
        destination.parentFile?.mkdirs()
        val temporary = File(destination.parentFile, "libvehicle_native.so.tmp")
        var found = false

        ZipInputStream(sourceApk.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.name == "lib/arm64-v8a/libvehicle_native.so" && !entry.isDirectory) {
                    temporary.outputStream().buffered().use { output -> zip.copyTo(output) }
                    found = true
                    zip.closeEntry()
                    break
                }
                zip.closeEntry()
            }
        }

        check(found && temporary.length() > 0L) {
            "所选 APK 中没有找到 arm64-v8a/libvehicle_native.so"
        }
        check(temporary.renameTo(destination) || temporary.copyTo(destination, overwrite = true).exists()) {
            "无法保存原生模块"
        }
        temporary.delete()

        // The library exports JNI symbols for com.carctrl.assistant.LibVehicleNative.
        System.load(destination.absolutePath)
        loaded = true
    }

    /** Prefer the library packaged in app/src/main/jniLibs; retain the local APK fallback during migration. */
    @Synchronized
    fun loadBundledOrExisting(context: Context): Boolean {
        if (loaded) return true
        check(Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "当前设备不是 ARM64，源模块只包含 arm64-v8a"
        }
        try {
            System.loadLibrary("vehicle_native")
            loaded = true
            return true
        } catch (_: UnsatisfiedLinkError) {
            // Migration fallback only. Remove the APK picker once the binary is packaged in both flavors.
        }
        return loadExisting(context)
    }

    @Synchronized
    fun loadExisting(context: Context): Boolean {
        if (loaded) return true
        val library = File(context.noBackupFilesDir, "native/libvehicle_native.so")
        if (!library.isFile || library.length() <= 0L) return false
        check(Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "当前设备不是 ARM64，源模块只包含 arm64-v8a"
        }
        System.load(library.absolutePath)
        loaded = true
        return true
    }

    fun isLoaded(): Boolean = loaded
}
