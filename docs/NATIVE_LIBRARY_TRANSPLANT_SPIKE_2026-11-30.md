# Native library transplant spike — 2026-11-30

## Binary inspection

Source: user-provided `车控助手v1.5.9alpha494修复小屏手机卡片尺寸、掉登录后刷新问题.apk`.

- Extracted `lib/arm64-v8a/libvehicle_native.so` (2,705,448 bytes).
- ELF64, AArch64, Android NDK r26d, minimum Android API 21.
- `DT_NEEDED`: `liblog.so`, `libc.so`, `libdl.so` only.
- JNI exports are hard-bound to `Java_com_carctrl_assistant_LibVehicleNative_*` symbols, including login, captcha, session renewal, vehicle list, vehicle info, vehicle selection and control.

## Why the binary is not yet copied into the watch APK

The native library is only one part of the integration. The target app must provide the exact Java class `com.carctrl.assistant.LibVehicleNative`, compatible native method names and descriptors, callback interface/lifecycle, initialization order, and expected data types. The source APK's JNI bridge is app-specific. A guessed Kotlin wrapper can compile but can fail at runtime with `UnsatisfiedLinkError`, JNI type mismatch, or native crash.

The APK contains only an ARM64 build of this library. This is compatible with an ARM64 Wear OS device in principle, but does not provide a 32-bit or x86 build.

## Current decision

This is a feasibility spike, not a completed transplant. The binary has been extracted and inspected locally, but it has not been added to the repository or loaded in the watch app. The JNI Java declarations and callback contract have not yet been fully recovered and verified, and no license/redistribution permission for embedding the third-party native binary has been established. Do not enable calls or claim login works until those checks and an on-device test pass.

Next implementation step: recover the exact `LibVehicleNative` Java declarations and callback contract from the source APK, verify redistribution permission, then add the ARM64 library and a guarded loader behind a feature flag. Keep CAPTCHA user-interactive and keep all vehicle commands behind the existing confirmation dialog.