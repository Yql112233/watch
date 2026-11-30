package com.geely.watch.nativebridge

import android.content.Context
import com.carctrl.assistant.LibVehicleNative
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Adapter for the locally imported, user-authorized ARM64 MidBridge module.
 *
 * The original APK registers one callback receiver at native callback slot 0.
 * Individual asynchronous requests use their own monotonically increasing IDs;
 * the receiver routes each result to the matching pending continuation.
 *
 * No credentials or callback payloads are logged or persisted here.
 */
class NativeMidBridgeClient(
    private val native: LibVehicleNative = LibVehicleNative()
) {
    data class Result(val requestId: Int, val value: Any?)

    private val lock = Any()
    private val nextId = AtomicInteger(10_000)
    private val pending = ConcurrentHashMap<Int, CancellableContinuation<Result>>()
    @Volatile private var initialized = false
    @Volatile private var callbackRegistered = false

    private val callback = object : LibVehicleNative.INativeCallback {
        override fun callback(callbackId: Int, value: Any?) {
            pending.remove(callbackId)?.let { continuation ->
                if (continuation.isActive) continuation.resume(Result(callbackId, value))
            }
        }
    }

    /** Call after NativeLibraryLoader.extractAndLoad(). */
    fun initialize(context: Context) {
        synchronized(lock) {
            if (initialized && callbackRegistered) return
            check(native.midInitialize(context.applicationContext)) {
                "原生车控模块初始化失败"
            }
            initialized = true
            check(native.registerCallback(0, callback)) {
                initialized = false
                "原生回调接收器注册失败"
            }
            callbackRegistered = true
        }
    }

    fun captchaUrl(challenge: String): String {
        checkReady()
        return native.midCaptchaUrlSync(challenge)
    }

    fun plan(): String {
        checkReady()
        return native.midPlanSync()
    }

    fun sessionText(): String {
        checkReady()
        return native.midSessionTextSync()
    }

    fun restoreSession(sessionText: String): Boolean {
        checkReady()
        return native.midRestoreSession(sessionText)
    }

    fun selectVehicle(vin: String): Boolean {
        checkReady()
        require(vin.isNotBlank()) { "VIN must not be blank" }
        return native.midSelectVehicle(vin)
    }

    fun selectedVin(): String {
        checkReady()
        return native.midSelectedVinSync()
    }

    suspend fun validateCaptcha(payloadJson: String): Result =
        awaitNative { id -> native.midCaptchaValidateAsync(id, payloadJson) }

    suspend fun login(account: String, password: String, certifyId: String): Result =
        awaitNative { id -> native.midLoginAsync(id, account, password, certifyId) }

    suspend fun renew(): Result =
        awaitNative { id -> native.midRenewAsync(id) }

    suspend fun carList(): Result =
        awaitNative { id -> native.midCarListAsync(id) }

    suspend fun carInfo(): Result =
        awaitNative { id -> native.midCarInfoAsync(id) }

    suspend fun carInfoRaw(): Result =
        awaitNative { id -> native.midCarInfoRawAsync(id) }

    suspend fun control(action: String, arg1: Int = 0, arg2: Int = 0, arg3: Int = 0): Result =
        awaitNative { id -> native.midControlAsync(id, action, arg1, arg2, arg3) }

    private fun checkReady() {
        check(initialized && callbackRegistered) { "原生模块尚未初始化" }
    }

    private suspend fun awaitNative(start: (Int) -> Boolean): Result {
        checkReady()
        val id = nextId.updateAndGet { current -> if (current >= Int.MAX_VALUE - 1) 10_000 else current + 1 }
        return withTimeout(45_000L) {
            suspendCancellableCoroutine { continuation ->
                pending[id] = continuation
                continuation.invokeOnCancellation { pending.remove(id, continuation) }
                try {
                    if (!start(id)) {
                        pending.remove(id, continuation)
                        if (continuation.isActive) {
                            continuation.resumeWithException(
                                IllegalStateException("原生模块未接受请求")
                            )
                        }
                    }
                } catch (error: Throwable) {
                    pending.remove(id, continuation)
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
            }
        }
    }
}
