package com.example.domain.model

enum class RegionCountry(
    val code: String,
    val displayName: String,
    val nodeLabel: String
) {
    BD(
        code = "BD",
        displayName = "Bangladesh",
        nodeLabel = "BD-DAC-01"
    ),
    IND(
        code = "IND",
        displayName = "India",
        nodeLabel = "IND-BOM-02"
    );

    companion object {
        fun fromCode(code: String): RegionCountry =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BD
    }
}

enum class ConnectionStateLabel {
    CHECKING,
    CONNECTED,
    DEGRADED,
    OFFLINE
}

data class ConnectionTelemetry(
    val state: ConnectionStateLabel = ConnectionStateLabel.CHECKING,
    val deviceNetworkOnline: Boolean = false,
    val latencyMs: Long? = null,
    val endpointHost: String = "",
    val bdDirectAvailable: Boolean = false,
    val statusDetail: String = "Initializing monitor"
)

enum class RequestPhase {
    IDLE,
    VALIDATING,
    DISPATCHING,
    COMPLETED,
    ERROR
}

enum class LogLevel(val tag: String) {
    INFO("INFO"),
    OK("OK"),
    WARN("WARN"),
    ERR("ERR")
}

data class TerminalLogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

sealed interface GuildValidationResult {
    data object Valid : GuildValidationResult
    data class Invalid(val reason: String) : GuildValidationResult
}

data class AppSettings(
    val backendBaseUrl: String = DEFAULT_BACKEND_URL,
    val bearerToken: String = "",
    val timeoutSeconds: Int = 10,
    val defaultCountry: RegionCountry = RegionCountry.BD,
    val bdDirectEnabled: Boolean = true,
    val overlayDefaultEnabled: Boolean = false,
    val autoScrollLogs: Boolean = true,
    val heartbeatIntervalSeconds: Int = 30
) {
    companion object {
        const val DEFAULT_BACKEND_URL = "https://api.zxglory.authorized.local/"
    }
}
