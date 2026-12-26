# Native Kotlin implementation plan and acceptance gates

## Completed in this increment
- Kotlin/Jetpack Compose Android shell.
- Client route catalogue based on extracted APK strings.
- HTTPS-only API configuration parser that fails closed when no API origin is supplied.
- Read-only API reachability probe with bounded timeouts.
- Unit tests for API configuration.
- GitHub Actions workflow for unit tests and debug APK assembly.

## Sequential implementation gates
1. Static evidence: inventory APK, decode manifest/resources, extract DEX and bundle metadata, map all visible screens and strings.
2. UI parity: reproduce each screen and navigation path from runtime screenshots/recordings.
3. Identity: implement the verified auth protocol, secure token storage, expiry/refresh, logout and biometric re-entry.
4. Data: implement validated API DTOs, pagination, error mapping, caching and WebSocket event contracts.
5. Broker: implement OANDA/MT5 flows only against authorised demo/test accounts and their documented request schemas.
6. Bots: implement create/edit/configuration/start/stop/emergency-stop with idempotency, server-side state reconciliation and audit logging.
7. Positions/history: implement close-position safeguards, account/environment scoping and reconciliation.
8. Subscription/notifications: implement billing validation and push registration with server verification.
9. Release: instrumented tests, accessibility checks, security review, signed release build and staged rollout.

## Production safety invariants
- No guessed API host, HTTP method, payload, broker credentials or strategy parameters.
- No real-money order execution until request/response schemas and risk controls are verified end-to-end.
- HTTPS only; secrets must never be committed.
- Start/stop controls must reflect server-confirmed state, not optimistic local toggles.
- Emergency stop must be independently available and tested before any live execution is enabled.
