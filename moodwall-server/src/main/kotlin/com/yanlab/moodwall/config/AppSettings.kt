package com.yanlab.moodwall.config

data class AppSettings(
    val port: Int,
    val database: DatabaseConfig,
    val pocketBaseUrl: String,
    val featureFlags: FeatureFlags = FeatureFlags()
)

data class DatabaseConfig(
    val jdbcUrl: String,
    val driver: String,
    val username: String,
    val password: String,
    val maxPoolSize: Int
)

data class FeatureFlags(
    val commentPreviewLimit: Int = 2
)

object AppSettingsProvider {
    fun load(): AppSettings {
        val port = envInt("MOODWALL_PORT", envInt("PORT", 8080))
        val dbUrl = env("DB_URL")
            ?: env("MOODWALL_DB_URL")
            ?: "jdbc:postgresql://localhost:5432/moodwall"
        val dbUser = env("DB_USER")
            ?: env("MOODWALL_DB_USER")
            ?: "moodwall"
        val dbPass = env("DB_PASSWORD")
            ?: env("DB_PASS")
            ?: env("MOODWALL_DB_PASSWORD")
            ?: "moodwall"
        val driver = env("MOODWALL_DB_DRIVER") ?: "org.postgresql.Driver"
        val poolSize = envInt("MOODWALL_DB_MAX_POOL", 10)
        val pbUrl = env("POCKETBASE_URL")
            ?: env("PB_URL")
            ?: env("MOODWALL_PB_URL")
            ?: "http://127.0.0.1:8090"

        return AppSettings(
            port = port,
            database = DatabaseConfig(
                jdbcUrl = dbUrl,
                driver = driver,
                username = dbUser,
                password = dbPass,
                maxPoolSize = poolSize
            ),
            pocketBaseUrl = pbUrl
        )
    }

    private fun env(name: String): String? = System.getenv(name)?.takeIf { it.isNotBlank() }

    private fun envInt(name: String, default: Int): Int =
        env(name)?.toIntOrNull() ?: default
}
