# 吉利车控 Wear OS

Galaxy Watch 6 Classic LTE / Wear OS standalone app.

## Build variants\n- `watchDebug`: Wear OS round-screen package (`com.geely.watch.watch`).\n- `phoneDebug`: Android phone package (`com.geely.watch.phone`) with a separate rectangular vehicle cockpit.\n- Both variants share repositories, encrypted token storage, command capability gating, and the same mandatory second-confirmation dialog.\n\n## Current implementation
- Chinese Wear OS login and vehicle-control UI.
- Authentication, CAPTCHA, account-vehicle, and vehicle-control repository boundaries.
- Android Keystore-backed token storage.
- HTTPS transport with platform certificate validation.
- GitHub Actions Debug APK build.

## Mainland Geely traffic observations
The user's PCAPdroid metadata showed official-app HTTPS/TLS connections to:
- `api-gw-toc.geely.com` — observed account/business gateway host; exact API role and paths are unverified.
- `captcha4.geely.com` — observed during the user's image-selection challenge; challenge protocol is unverified.
- `gric-api.geely.com` — observed vehicle-business candidate; exact API role is unverified.
- `gric-hf-api.geely.com` — observed auxiliary service candidate; exact API role is unverified.

These are host observations only. TLS metadata does not reveal HTTP paths, bodies, response schemas, signing algorithms, tokens, or call relationships. The app must not send credentials or vehicle commands to these hosts based only on SNI/traffic volume.

## Current limitations
- Real mainland Geely authentication is NOT connected.
- Interactive CAPTCHA provider integration is NOT connected. `CaptchaRepository` is a safe interface boundary only.
- Account vehicle discovery is NOT connected.
- Vehicle control is NOT connected.
- Static endpoint strings and a 2023 Xingrui command export are not a verified contract for the 2025 Xingyue L.

Do not enter real credentials into this prototype. No password, SMS code, access token, full VIN, private key, or captured session data should be committed or logged.

## Enabling real integration
A verified, authorized mainland authentication and vehicle API contract is required, including challenge request/response formats, token exchange/refresh, vehicle authorization, command capability mapping, signing rules, and operation-result polling. Keep authentication, CAPTCHA, vehicle discovery, and vehicle control as separate repository implementations.

## Build
GitHub Actions -> Android CI -> latest successful run -> artifact `geely-control-apks` (contains phone and watch APKs).


## Integration evidence
See [docs/MAINLAND_AUTH_EVIDENCE.md](docs/MAINLAND_AUTH_EVIDENCE.md) for the confirmed PCAP observations, unverified static APK path candidates, and the exact evidence required before enabling mainland authentication or vehicle requests.
