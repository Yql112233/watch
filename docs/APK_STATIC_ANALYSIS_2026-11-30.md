# APK static analysis — 2026-11-30

This note records facts recovered from the user-supplied APK files. It does not claim that the endpoints are authorized for third-party use or that the watch app is connected.

## Files inspected

- G-Panel-latest.apk — SHA-256: 3376d9ea4b85153ca1c1686b26068f94b6d427a963ab672573b1666cd4e8ace0
- 吉利呱啦-9.5.1-1274.apk — SHA-256: 90add0c65604392ade36fe94d09f6e2dc9c2772c0a4a35432bb72bcedc6b6fa6
- 车控助手v1.5.9alpha494修复小屏手机卡片尺寸、掉登录后刷新问题.apk — SHA-256: c605131a99dd7b6a5fd3f4ab35d02357928088b1d7861bae86849f5a90b03a40

## G-Panel / 吉利呱啦 authentication evidence

The DEX contains a structured `com.geely.status.data.GeelyAuth` implementation. The 吉利呱啦 9.5.1 DEX exposes these method names:

- `captchaUrl()`
- `fetchPublicKey()`
- `login(account, password, certifyId)`
- `validateCaptcha(JSONObject)`
- `exchangeJwt(loginToken)`
- `caCall(...)`, `hmacCa(...)`, `hmacSign(...)`, `signHeaders(...)`, `xSign(...)`

Observed flow and path strings:

1. Build an interactive Geetest page URL at `https://captcha4.geely.com/www/gt4-index.html?data=...`. The app presents the challenge in a WebView and receives a JSON callback; this is not a CAPTCHA bypass.
2. Submit the user's challenge result to `POST /api/v1/security/geeTestV4/validate`. The code recognizes `lot_number/lotNumber`, `gen_time/genTime`, `captcha_output/captchaOutput`, and `pass_token/passToken`; it extracts `data.certifyId`.
3. Fetch a password-encryption public key with `GET /api/v1/user/account/secret` and `scene=login`.
4. Encrypt the password using RSA/ECB/PKCS1Padding, then call `POST /api/v2/userCenter/login/usePassword`.
5. Exchange the returned login token through `GET /auth/accessCode` (clientId is embedded in the supplied app), then `POST https://gric-api.geely.com/ms-midground-user/api/v1.0/user/auth/get/token` with `authCode` and `identityType=1`.
6. The result contains an access token; the DEX also refers to refresh-token and user-id fields.

The APK contains app-specific HMAC/signature material and canonicalization logic. This report intentionally does not reproduce those key values. The exact signing implementation still needs a clean, reviewable port and tests; merely copying endpoint strings is not sufficient.

## Vehicle API evidence in G-Panel / 吉利呱啦

Observed request paths include:

- `GET /ms-vehicle-core/api/v1.0/vehicle/favorite-vehicles`
- `POST /ms-remote-control/api/v1.0/remoteControl/control`
- `GET /ms-remote-control/api/v1.0/remoteControl/queryProcessResult?sessionId=...`
- `GET /ms-vehicle-status/api/v2.0/vehicle/status/latest?latest=&target=new`

The control body uses `serviceId`, `command`, `setting.serviceParameters`, and `operationScheduling`. The code has a request-signing helper and a vehicle-identifier transformation. A 2023 Xingrui static command mapping is not proof that every command is supported on the 2025 Xingyue L.

## Car Control Assistant native implementation

The supplied APK contains `lib/arm64-v8a/libvehicle_native.so`, a Rust native library, and Java JNI declarations under `com.carctrl.assistant.LibVehicleNative`. Confirmed JNI method signatures include:

- `midInitialize(Context)`
- `midCaptchaUrl(String)`
- `midCaptchaValidateAsync(callbackId, payloadJson)`
- `midLoginAsync(callbackId, account, password, certifyId)`
- `midPlanSync()`, `midRenewAsync(callbackId)`
- `midCarListAsync(callbackId)`, `midSelectVehicle(vin)`
- `midCarInfoAsync(callbackId)`, `midControlAsync(callbackId, action, int, int, int)`

Its JavaScript layer gates business calls on session planning/renewal and routes vehicle read/control calls through `MidBridge`. Its native library contains its own network stack and refers to `geely-user-api.geely.com` and `captcha4.geely.com`.

This is an app-specific closed native implementation, not a portable HTTP contract. Copying the .so alone is insufficient: its JNI package/class names, callback protocol, entity types, initialization lifecycle, and native ABI must all match. This project does not yet include that library or a verified license/redistribution grant, so it has not been embedded.

## Status

- Static APK inspection: completed for DEX strings, method declarations, JNI signatures, JS bridge, and native symbols.
- Watch UI and second-confirmation flow: already present in the repository.
- Live Geely login, CAPTCHA UI/verification, token exchange/refresh, account vehicle list, and vehicle-control transport: not yet connected.
- No APK build or real-account login test is claimed by this note.

Never commit account passwords, SMS codes, tokens, cookies, full VINs, or app signing secrets. Keep Geetest user-interactive and do not bypass provider checks.
