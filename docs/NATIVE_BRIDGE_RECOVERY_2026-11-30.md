# Native bridge recovery — 2026-11-30

## What was recovered from the user-provided APK

The ARM64 library was re-extracted from the supplied Car Control Assistant APK and its exported JNI symbols were enumerated. The exports confirm that the library is not a generic Geely SDK: every native entry point is bound to the package/class name `com.carctrl.assistant.LibVehicleNative`.

Observed exported methods include:

- Lifecycle/session: `initialize`, `deInitialize`, `midInitialize`, `midPlanSync`, `midRenewAsync`, `midRestoreSession`, `logoutSync`
- CAPTCHA/login: `midCaptchaUrlSync`, `midCaptchaValidateAsync`, `midLoginAsync`, `loginAsync`, `loginWithAuthorizationAsync`
- Vehicle selection/data: `midCarListAsync`, `midSelectVehicle`, `midSelectedVinSync`, `midCarInfoAsync`, `midCarInfoRawAsync`, `getCarListAsync`, `getCarInfoAsync`
- Control: `midControlAsync`, `controlSeatPreheating`, `findCarAsync`, `openTrunk`, `openWindowAsync`, `startAirConditionAsync`, `startEngineAsync`, `unlockAsync`

This confirms the prior method-name inventory, and additionally reveals that the app has both a mid-platform path and a separate legacy set of methods.

## Recovered application-level bridge contract

The APK bundles `assets/public/assets/lg-mid.js`. Its code shows the app does not call JNI directly from its UI. It uses a Capacitor plugin named `MidBridge` and routes existing `VehicleBridge` calls through it.

The observed login/session sequence is:

1. The UI calls `MidBridge.captcha()`.
2. The plugin returns a one-time `certifyId` after the user completes the interactive Geetest challenge.
3. The UI calls `MidBridge.login({account, password, certifyId})`.
4. Before vehicle reads or commands, the app calls `MidBridge.plan()`.
5. When the plan says renewal is required, it calls `MidBridge.renew()`; otherwise it requires a usable session.
6. It routes vehicle list, vehicle info, selection and control actions through the same `MidBridge` plugin.

The JS routing table includes lock/unlock, find car, trunk, engine start/stop, open/close/vent windows, air-conditioning on/off and seat heating on/off. The source explicitly prevents automatic fallback/retry for vehicle commands because a failed response can occur after a command was already dispatched. This is an important safety behavior to preserve.

## What remains unverified

- The complete Java method descriptors, callback object contract and initialization lifecycle have not yet been reconstructed from DEX bytecode. Exported JNI names alone do not prove argument/return types.
- No independent license or redistribution permission was found for embedding `libvehicle_native.so` in a different app. It is therefore not copied into this repository.
- No ARM64 Wear OS runtime test has been performed.
- The source APK's JS bridge is application-specific. Copying only the native binary, or guessing a wrapper class, is not a valid transplant.
- The source app's vehicle compatibility claims do not establish that every command is supported by the user's 2025 Xingyue L.

## Next engineering gate

Before any binary is embedded, obtain permission to redistribute/use the native library and recover the exact Java/JNI descriptors and plugin callback contract. Then a guarded ARM64-only integration can be built and tested on the watch. Until then, the watch app must continue to report authentication and vehicle control as not configured; it must not simulate a successful login or send guessed commands.
