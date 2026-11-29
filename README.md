# 吉利车控 Wear OS

Galaxy Watch 6 Classic LTE / Wear OS standalone app.

## Current build
- Chinese watch login screen (account + password fields, show/hide password)
- Authentication repository boundary
- Internet permission and GitHub Actions Debug APK build
- Login is intentionally NOT connected yet. The current static APK analysis only identified endpoint strings, not the complete request contract, password encryption, challenge/captcha flow, signatures, or TSP token exchange.

## Important security note
Do not enter a real Geely password in this prototype. The login button validates fields and then clears the password; it does not transmit or store credentials.

## Required to enable real login
A verified official Geely authentication contract or authorized SDK/test integration is required. Do not commit passwords, SMS codes, access tokens, VINs, private keys, or captured session data.

## Build
GitHub Actions -> Android CI -> latest successful run -> artifact `watch-debug-apk`.
