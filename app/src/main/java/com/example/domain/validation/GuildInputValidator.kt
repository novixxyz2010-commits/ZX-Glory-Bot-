package com.example.domain.validation

import com.example.domain.model.GuildValidationResult
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object GuildInputValidator {
    private const val MIN_LENGTH = 8
    private const val MAX_LENGTH = 12

    fun sanitizeDigitsOnly(raw: String): String =
        raw.filter { it.isDigit() }.take(MAX_LENGTH)

    fun validateGuildId(guildId: String): GuildValidationResult {
        val trimmed = guildId.trim()
        return when {
            trimmed.isEmpty() ->
                GuildValidationResult.Invalid("Guild ID is required.")
            !trimmed.all { it.isDigit() } ->
                GuildValidationResult.Invalid("Guild ID must contain numeric digits only (0-9).")
            trimmed.length < MIN_LENGTH ->
                GuildValidationResult.Invalid("Guild ID must be at least $MIN_LENGTH digits (currently ${trimmed.length}).")
            trimmed.length > MAX_LENGTH ->
                GuildValidationResult.Invalid("Guild ID cannot exceed $MAX_LENGTH digits.")
            trimmed.all { it == '0' } ->
                GuildValidationResult.Invalid("Guild ID cannot be all zeros.")
            else -> GuildValidationResult.Valid
        }
    }

    fun validateBackendUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return "Backend URL cannot be empty."
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return "Secure HTTPS required: URL must start with https://"
        }
        val parsed = trimmed.toHttpUrlOrNull()
            ?: return "Invalid HTTPS URL format."
        if (parsed.host.isBlank()) {
            return "Backend URL must include a valid hostname."
        }
        return null
    }

    fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }
}
