# AI Trading Bot — Native Kotlin Android reconstruction

This repository contains the native Kotlin/Jetpack Compose reconstruction and reverse-engineering evidence for the supplied AI Trading Bot Android package.

## Recovered APK identity
- Package: `com.aitradingbotmobile`
- Original version: `1.5.1` (versionCode 40)
- Original SDK range: min 24, target/compile 36
- Native reconstruction package: same application ID, versionCode 41
- Original app uses a React Native client bundle, Firebase components, Google Play Billing, OANDA and MT5 client flows.

## Repository contents
- `docs/REVERSE_ENGINEERING_REPORT.md`: architecture, routes, integrations and manifest findings.
- `docs/EXTRACTED_CLIENT_EVIDENCE.md`: evidence recovered from the actual APK.
- `docs/IMPLEMENTATION_PLAN.md`: sequential implementation and production acceptance gates.
- `tools/analyze_apk.py`: repeatable APK inventory and curated route-presence extractor.
- `app/`: Kotlin/Jetpack Compose Android project with Home, Bots, Accounts, Positions/History and Settings screens.
- `app/src/main/java/.../data`: route catalogue, HTTPS API configuration and bounded read-only API probe.
- `app/src/main/java/.../security`: Android Keystore-backed token storage.
- `.github/workflows/android-ci.yml`: Python tests, Kotlin unit tests, Python and Kotlin unit tests, debug build and minified release build.

## Build
Requires JDK 17, Gradle 8.11.1 and Android SDK 36.

Supply the authorised HTTPS API origin as a Gradle property:
```bash
gradle -PAPI_BASE_URL=https://your-authorised-api.example/ testDebugUnitTest assembleDebug assembleRelease
```

The API origin is not guessed or hardcoded. Do not put tokens or broker credentials in Gradle properties committed to source control.

## Safety and signing
The reconstructed application uses the original package ID so it can occupy the same Android application identity. Updating an already-installed original APK still requires the original signing key; without it Android will reject an in-place update. A separately signed test build can be installed after uninstalling the original, but that removes its local app data.

Trading mutations remain fail-closed until the original service contract, authentication flow, broker request/response payloads, strategy execution semantics and risk controls are verified. Client route strings alone are not sufficient evidence to place real orders. No demo/live credentials or signing keys are included.
