# Mainland Geely integration evidence and next implementation gate

This document is the hand-off contract for implementing the mainland China account flow. It intentionally distinguishes observed facts from hypotheses. No network request is enabled by this document.

## Confirmed observations

The official Geely Android app was logged in and displaying the user's vehicle while PCAPdroid recorded TLS metadata:

| Host | Observation | What this does not prove |
|---|---|---|
| `api-gw-toc.geely.com` | TLS connections began immediately after DNS resolution during app startup/login window | That this host owns password login, any particular URL path, or a specific token exchange |
| `captcha4.geely.com` | High receive volume coincided with the image-selection challenge shown by the official app | CAPTCHA vendor, challenge schema, image URL, selection payload, verification response |
| `gric-api.geely.com` | TLS connections began after the challenge window | Vehicle-list endpoint, vehicle-control endpoint, or authentication requirements |
| `gric-hf-api.geely.com` | Several TLS connections occurred around the vehicle-home transition | Its service role or relationship to `gric-api` |

TLS metadata provides host, IP, timing, byte counts, and packet counts. It does not reveal HTTP method/path, headers, body, response, cookies, tokens, or signing algorithms.

## Static APK string candidates (unverified)

Strings recovered from the supplied APK include these candidate paths:

- `/api/v2/userCenter/login/usePassword`
- `/api/v2/userCenter/login/useCode`
- `/api/v2/userCenter/oneClickLogin`
- `/auth-center/account/session`
- `/auth/account/session/secure`
- `/auth/lid/token`

The APK is protected and contains native security components. These strings are not proof that the paths are active, belong to the observed gateway, accept the displayed UI's credentials, or can be called without additional challenge/signature steps. Do not probe them with real credentials or guessed JSON.

## Required contract before enabling authentication

An authorized SDK, official integration document, or provider-approved test environment must establish all of the following:

1. Account login request and response schema for password and SMS modes.
2. Whether a pre-login device registration, nonce, client attestation, or session bootstrap is required.
3. CAPTCHA challenge creation, image delivery, challenge lifetime, user-selection encoding, verification request, and retry/expiry semantics.
4. SMS send prerequisites, rate-limit responses, and SMS login exchange.
5. Access-token and refresh-token formats, expiry, refresh, revocation, and logout behavior.
6. Required headers, canonicalization, request signing, key provisioning, and clock-skew rules.
7. Error-code mapping and account lock/risk-control behavior.

No password, SMS code, access token, refresh token, cookie, private key, or complete VIN belongs in source control, crash reports, or debug logs.

## Required contract before enabling vehicle services

The account-vehicle API and vehicle-control API must be documented separately. Required details include:

- Account-scoped vehicle-list request/response and stable opaque vehicle identifier.
- Server-provided series/model metadata and per-vehicle command capability discovery.
- Vehicle authorization/ownership checks.
- Exact command payloads and server-side signing rules.
- Operation acceptance versus terminal completion, including polling or push result semantics.
- Per-command preconditions, unsupported responses, timeout behavior, and safe retry rules.

A static 2023 Xingrui command export is not a verified contract for a 2025 Xingyue L. Never infer that a command is supported because its enum exists in this app.

## Implementation gates

- Gate A: authorized auth + CAPTCHA contract supplied and reviewed.
- Gate B: authentication adapter implemented with redacted diagnostics and tests using provider-approved fixtures.
- Gate C: account vehicle adapter implemented and tested against approved fixtures.
- Gate D: vehicle-specific capabilities and operation-result polling verified.
- Gate E: only then build an APK for a real-device test.

Until Gate A is satisfied, the default repositories must remain non-networking. This is intentional fail-closed behavior, not a partially working login.
