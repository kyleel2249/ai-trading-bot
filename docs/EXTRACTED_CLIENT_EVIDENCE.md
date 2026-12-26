# Extracted client evidence from supplied APK

This note records strings recovered directly from `assets/index.android.bundle` in the uploaded APK. Strings establish that a label/route is present in the client, not that the backend route is live or its contract is known.

## Product and workflow strings

- Product identity: `AITradingBot`; public domain: `autotraderbot.ai`.
- Screens/features indicated by strings: About, Create & Edit Bot, Settings, trading history, positions, bot setup, broker selection, referral, profile/account, consent, subscription plans, notification settings, news/economic calendar and performance.
- OANDA practice account is explicitly referenced.
- The client text says switching to MT5 requires removing the OANDA account and setting up MT5 in the Windows desktop client.
- The client text says switching to OANDA cloud trading requires removing the MT5 account and connecting OANDA.
- Client text references a maximum of three broker changes.
- Trading risk disclosure is present: forex and CFDs involve significant risk of loss; past performance does not guarantee future results.

## Route fragments found

The bundle contains these route fragments (the original minified string may concatenate adjacent symbols):

- Bot lifecycle: `/api/bot/start`, `/api/bot/stop`, `/api/bot/emergency-stop`.
- Bot setup: `/api/bot-config`, `/api/bot-configs`, `/api/bot-limits`, `/api/bot/create`, `/api/mobile/bot`.
- Broker: `/api/mt5-accounts`, `/api/mt5/switch-mode`, `/api/mobile/oanda/account`, `/api/mobile/oanda/account-summary`, `/api/mobile/oanda/bot-state`, `/api/mobile/oanda/switch-environment`, `/api/mobile/oanda/enroll`.
- Market/account: `/api/currency-pairs/available`, `/api/account-info/live-cache`, `/api/stats`.
- Positions/history: `/api/positions`, `/api/trades_closed`, `/api/position-manager/close-position`, `/api/position-manager/status`, `/api/position-manager/live-cache`.
- Calendar/news: `/api/mobile/economic-events`, `/api/news/events`, `/api/news/blackout/all`, `/api/news/realtime-blackout-status`.
- Subscription: `/api/subscription/current`, `/api/subscription/entitlements`, `/api/subscription/trial-status`, `/api/subscription/payment-method`, `/api/subscription/stripe-invoices`.
- Notifications: `/api/notification-settings`, `/api/mobile/notifications/seen`, `/api/mobile/register-device`, `/api/mobile/unregister-device`.
- Account: `/api/mobile/check-consent`, `/api/mobile/accept-consent`, `/api/mobile/verify-email-code`, `/api/mobile/resend-verify-code`, `/api/mobile/forgot-password`, `/api/mobile/reset-password`, `/api/profile/request-deletion`, `/api/profile/cancel-deletion`, `/api/mobile/biometric-login`, `/api/mobile/biometric-token`.
- Permissions/referral: `/api/trading-permission/status`, `/api/trading-permission/request`, `/api/referral`.

## URL evidence

The bundle contains links to:
- `https://autotraderbot.ai/forgot-password`
- `https://autotraderbot.ai/privacy`
- `https://autotraderbot.ai/terms#risk-disclosure`
- `https://developer.oanda.com/rest-live-v20/introduction/`
- `https://hub.oanda.com/apply/demo`
- Google Play listing for package `com.aitradingbotmobile`.

No authoritative API origin was reliably recovered from these URL strings. The reconstruction therefore requires an explicit HTTPS API base URL instead of embedding a guessed host.

## Native package observations

The APK ZIP contains three DEX files, a React Native JavaScript bundle, AndroidX/React Native resources and Firebase-related metadata. The manifest is binary Android XML and must be decoded with an Android manifest tool for a full component/permission audit. The bundle is compiled and minified; readable string extraction is not equivalent to recovering source-level JavaScript or trading strategy code.

## Reverse-engineering boundaries

The APK contains the client, not necessarily the server's strategy engine. Strategy parameters, server-side decision logic, request payload schemas, WebSocket events, auth refresh rules, broker account secrets and production environment settings cannot be safely inferred from route names. No credentials or tokens are embedded in this reconstruction.
