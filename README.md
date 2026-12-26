# AI Trading Bot — Native Android reconstruction

This repository contains the initial static reverse-engineering evidence and a native Kotlin/Jetpack Compose reconstruction scaffold for the supplied `AI Trading Bot.apk`.

## Status
- APK archive inventory and static bundle-string extraction: initial pass completed.
- Reverse-engineering report: `docs/REVERSE_ENGINEERING_REPORT.md`.
- Native Android starter project: Kotlin + Jetpack Compose under `app/`.
- Broker APIs, authentication, strategies, and real order execution: not implemented yet. Start/Stop is a local UI preview only and does not contact a server or place trades.
- Exact screen parity and functional parity require runtime inspection, validated backend contracts, and authorised test credentials.

## Build
Open in Android Studio with JDK 17 and Android SDK 35, then sync and build. A Gradle wrapper is not included in this initial commit.

## Security
Do not commit broker credentials, access tokens, signing keys, or production environment files. Live order execution must remain disabled until broker permissions, sizing, risk controls, and emergency-stop behaviour are independently verified.

The supplied original APK is not included; findings are recorded under `docs/` and `forensics/`.
