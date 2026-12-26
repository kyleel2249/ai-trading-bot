package ai.tradingbot.mobile.data

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Fail-closed API configuration. Supply API_BASE_URL through Gradle property
 * or -PAPI_BASE_URL=https://your-authorised-api.example/ . No endpoint is guessed.
 */
data class ApiConfiguration(val baseUrl: HttpUrl?) {
    val isConfigured: Boolean get() = baseUrl != null

    companion object {
        fun from(raw: String?): ApiConfiguration {
            val url = raw?.trim()?.takeIf(String::isNotEmpty)?.toHttpUrlOrNull()
                ?.takeIf { it.isHttps && it.username.isEmpty() && it.password.isEmpty() }
            return ApiConfiguration(url)
        }
    }
}
