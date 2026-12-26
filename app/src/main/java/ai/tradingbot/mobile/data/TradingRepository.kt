package ai.tradingbot.mobile.data

import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface ConnectionState {
    data object NotConfigured : ConnectionState
    data object Connected : ConnectionState
    data class Failed(val reason: String) : ConnectionState
}

/**
 * Read-only connectivity probe. Trading mutations are deliberately not exposed here:
 * the APK does not disclose enough verified request/response schema to safely place
 * or close real orders. This prevents a reconstructed client from guessing trades.
 */
class TradingRepository(
    private val baseUrl: HttpUrl?,
    private val bearerToken: () -> String?,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    fun checkApiReachability(): ConnectionState {
        val base = baseUrl ?: return ConnectionState.NotConfigured
        return try {
            val request = Request.Builder()
                .url(base.newBuilder().addPathSegments("api").addPathSegments("stats").build())
                .apply { bearerToken()?.takeIf(String::isNotBlank)?.let { header("Authorization", "Bearer $it") } }
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) ConnectionState.Connected
                else ConnectionState.Failed("Server returned HTTP ${response.code}")
            }
        } catch (error: IOException) {
            ConnectionState.Failed(error.message ?: "Network request failed")
        } catch (error: IllegalArgumentException) {
            ConnectionState.Failed("Invalid API configuration")
        }
    }
}
