package ai.tradingbot.mobile.data

import org.junit.Assert.*
import org.junit.Test

class ApiConfigurationTest {
    @Test fun missingUrlFailsClosed() {
        assertFalse(ApiConfiguration.from(null).isConfigured)
        assertFalse(ApiConfiguration.from(" ").isConfigured)
    }

    @Test fun acceptsHttpsBaseUrl() {
        val config = ApiConfiguration.from("https://api.example.com/")
        assertTrue(config.isConfigured)
        assertEquals("api.example.com", config.baseUrl?.host)
    }

    @Test fun rejectsPlainHttp() {
        assertFalse(ApiConfiguration.from("http://api.example.com/").isConfigured)
    }

    @Test fun rejectsCredentialsEmbeddedInUrl() {
        assertFalse(ApiConfiguration.from("https://user:password@api.example.com/").isConfigured)
    }
}
