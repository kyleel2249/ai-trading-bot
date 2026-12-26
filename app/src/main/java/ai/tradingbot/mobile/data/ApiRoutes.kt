package ai.tradingbot.mobile.data

/**
 * Route fragments recovered from readable strings in the supplied client bundle.
 * They are not a server contract: HTTP methods and payload schemas must be verified
 * against an authorised backend or demo environment before enabling execution.
 */
object ApiRoutes {
    const val BOT_START = "/api/bot/start"
    const val BOT_STOP = "/api/bot/stop"
    const val BOT_EMERGENCY_STOP = "/api/bot/emergency-stop"
    const val BOT_CONFIG = "/api/bot-config"
    const val BOT_CONFIGS = "/api/bot-configs"
    const val BOT_LIMITS = "/api/bot-limits"
    const val BOT_CREATE = "/api/bot/create"
    const val MOBILE_BOT = "/api/mobile/bot"
    const val CURRENCY_PAIRS = "/api/currency-pairs/available"
    const val MT5_ACCOUNTS = "/api/mt5-accounts"
    const val MT5_SWITCH_MODE = "/api/mt5/switch-mode"
    const val OANDA_ACCOUNT = "/api/mobile/oanda/account"
    const val OANDA_ACCOUNT_SUMMARY = "/api/mobile/oanda/account-summary"
    const val OANDA_BOT_STATE = "/api/mobile/oanda/bot-state"
    const val OANDA_SWITCH_ENVIRONMENT = "/api/mobile/oanda/switch-environment"
    const val OANDA_ENROLL = "/api/mobile/oanda/enroll"
    const val POSITIONS = "/api/positions"
    const val CLOSED_TRADES = "/api/trades_closed"
    const val CLOSE_POSITION = "/api/position-manager/close-position"
    const val POSITION_MANAGER_STATUS = "/api/position-manager/status"
    const val POSITION_MANAGER_CACHE = "/api/position-manager/live-cache"
    const val ECONOMIC_EVENTS = "/api/mobile/economic-events"
    const val NEWS_EVENTS = "/api/news/events"
    const val NEWS_BLACKOUT = "/api/news/blackout/all"
    const val NEWS_BLACKOUT_STATUS = "/api/news/realtime-blackout-status"
    const val SUBSCRIPTION = "/api/subscription/current"
    const val ENTITLEMENTS = "/api/subscription/entitlements"
    const val TRIAL_STATUS = "/api/subscription/trial-status"
    const val NOTIFICATION_SETTINGS = "/api/notification-settings"
    const val TRADING_PERMISSION = "/api/trading-permission/status"
}
