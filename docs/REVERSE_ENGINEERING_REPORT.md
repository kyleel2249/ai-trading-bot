# AI Trading Bot APK — Reverse-engineering report (initial static pass)

**Input:** `AI Trading Bot.apk` supplied in this conversation  
**Package identifier observed in bundle/store URL:** `com.aitradingbotmobile`  
**Analysis type:** static archive inventory and readable-string extraction. No app installation, live traffic capture, authenticated API probing, or runtime instrumentation was performed.

## 1. Package inventory

- APK size: approximately 13 MiB.
- Android manifest: binary Android XML, 25,616 bytes.
- DEX files: `classes.dex` (6,968,780 bytes), `classes2.dex` (35,748 bytes), `classes3.dex` (1,235,072 bytes).
- React Native bundle: `assets/index.android.bundle` (2,305,328 bytes).
- Font asset: `assets/fonts/Ionicons.ttf` (389,724 bytes).
- Baseline profile assets are present under `assets/dexopt/`.
- ZIP inventory did not show packaged `lib/` native libraries.

React Native navigation/library strings strongly indicate a React Native client. The bundle is compiled rather than plain JavaScript source; its header/content are consistent with a Hermes/React Native bundle, but the exact Hermes bytecode version has not been independently validated here.

## 2. Product identity and client features evidenced by strings

The bundle contains `com.aitradingbotmobile`, brand text `AITradingBot`, public links for `autotraderbot.ai`, and social links for `AITradingBotLLC`.

Feature identifiers include bot creation/configuration/start/stop/emergency-stop, bot limits, currency-pair availability, OANDA account and bot state, MT5 account management and mode switching, positions, closed trades, position management, economic events, news blackout/event data, subscriptions, entitlements, payment methods, Stripe invoices, in-app purchase validation, referral, notifications, biometric login/token handling, consent, profile deletion, and trading-permission request/status.

These are client-side strings and identifiers. They do not prove every feature is enabled for every account or that corresponding server endpoints are currently healthy.

## 3. API route evidence

Readable bundle strings expose these route fragments. Some minified strings are concatenated with adjacent symbols, so fragments must be validated against runtime requests before use:

- `/api/bot/start`, `/api/bot/stop`, `/api/bot/emergency-stop`
- `/api/bot-config`, `/api/bot-configs`, `/api/bot-limits`, `/api/bot/create`, `/api/mobile/bot`
- `/api/mt5-accounts`, `/api/mt5/switch-mode`
- `/api/mobile/oanda/account-summary`, `/api/mobile/oanda/account`, `/api/mobile/oanda/switch-environment`, `/api/mobile/oanda/bot-state`, `/api/mobile/oanda/enroll`
- `/api/currency-pairs/available`
- `/api/positions`, `/api/trades_closed`
- `/api/position-manager/close-position`, `/api/position-manager/status`, `/api/position-manager/live-cache`
- `/api/account-info/live-cache`
- `/api/trading-permission/status`, `/api/trading-permission/request`
- `/api/subscription/current`, `/api/subscription/entitlements`, `/api/subscription/trial-status`, `/api/subscription/payment-method`, `/api/subscription/stripe-invoices`
- `/api/mobile/iap/google/validate`, `/api/mobile/iap/apple/validate`
- `/api/mobile/economic-events`
- `/api/news/blackout/all`, `/api/news/events`, `/api/news/realtime-blackout-status`
- `/api/notification-settings`, `/api/mobile/notifications/seen`, `/api/mobile/register-device`, `/api/mobile/unregister-device`
- `/api/mobile/verify-email-code`, `/api/mobile/resend-verify-code`, `/api/mobile/forgot-password`, `/api/mobile/reset-password`
- `/api/mobile/check-consent`, `/api/mobile/accept-consent`, `/api/mobile/bug-report`
- `/api/profile/request-deletion`, `/api/profile/cancel-deletion`, `/api/referral`, `/api/stats`

This is an extraction-derived route inventory, not an API specification. HTTP methods, payload schemas, authentication, response shapes, pagination, rate limits, and server base URL remain to be recovered.

## 4. External integrations evidenced

- **OANDA:** account routes and a link to OANDA REST v20 developer documentation and OANDA Hub.
- **MetaTrader 5:** MT5 account routes and environment/mode switching identifiers.
- **Firebase:** Firebase messaging and migration references; exact products/configuration require manifest/resource inspection.
- **Socket.IO/WebSocket:** WebSocket module and Socket.IO migration strings; exact namespace/events/authentication are unknown.
- **Google Play Billing / IAP:** Google validation and subscription-management strings.
- **Stripe:** invoice and payment-method route strings.
- **React Navigation / React Native:** navigation and native library strings.

## 5. Trading logic — not yet recovered

This static pass identifies lifecycle and data routes, but does not establish strategy rules, indicator parameters, entry/exit criteria, sizing, stop/take-profit rules, retries, or broker order payloads. These must not be guessed. Follow-up work should decode the Hermes bundle, inspect DEX code, map relevant modules, and inspect controlled runtime behaviour using authorised demo/test accounts.

## 6. Security review — pending

The manifest has not yet been decoded into a complete permission/component report. Follow-up checks should cover exported activities/providers/receivers, network security config, backup policy, cleartext traffic, certificate pinning, token persistence, Android Keystore use, deep links, WebSocket authentication, and sensitive logging.

## 7. Native reconstruction status

`app/` contains a Kotlin/Jetpack Compose starter shell with Home, Bots, Accounts, History, and Settings navigation. Its Start/Stop control is a local preview only: it does not call a backend or place trades. OANDA/MT5 integrations, exact screen parity, real-time updates, authentication, subscription handling, and live execution remain future implementation stages dependent on validated API contracts and test credentials.

## 8. Evidence limitations

This is an initial static analysis, not complete reverse engineering. A faithful functional clone cannot be guaranteed from the APK alone when server-side business logic, remote configuration, broker credentials, or proprietary backend services are not included. Runtime captures and authorised test access are needed to close those gaps.


## 9. Decoded Android manifest (binary XML)

The supplied manifest was decoded directly from the APK's Android binary XML string pool and start-element records:

- Original app version: `1.5.1` (versionCode `40`).
- Package: `com.aitradingbotmobile`.
- `minSdkVersion=24`; `targetSdkVersion=36`; `compileSdkVersion=36`.
- Main activity: `com.aitradingbotmobile.MainActivity`, exported, `singleTask` launch mode.
- Application class: `com.pairip.application.Application`.
- `android:allowBackup=false`; `android:usesCleartextTraffic=false`; native libraries are not extracted from the APK at install time.
- Deep link: verified HTTPS host `autotraderbot.ai`, path prefix `/r/`, with auto-verify enabled.
- Explicit permissions include INTERNET, POST_NOTIFICATIONS, USE_BIOMETRIC, USE_FINGERPRINT, WAKE_LOCK, ACCESS_NETWORK_STATE, Google Play BILLING, Firebase C2DM receive, and Play licensing.
- Providers and services include React Native WebView file provider, Firebase Crashlytics and Messaging components, Firebase initialization, Google sign-in, Play Billing, AndroidX Startup, and profile installer components.
- Crashlytics collection is disabled in manifest metadata.
- The main activity is the only app activity declared with the launcher intent filter; the app also declares several library-owned activities, services, receivers and providers.

This is a manifest-level observation. The full binary manifest is not included in the repository; only the findings are recorded. Exported library receivers/services should be checked against their permissions and intent filters during the security review.
