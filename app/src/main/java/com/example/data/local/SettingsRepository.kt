package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppSettings
import com.example.domain.model.RegionCountry
import com.example.domain.validation.GuildInputValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zxGloryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zx_glory_ob56_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val BACKEND_BASE_URL = stringPreferencesKey("backend_base_url")
        val BEARER_TOKEN = stringPreferencesKey("bearer_token")
        val TIMEOUT_SECONDS = intPreferencesKey("timeout_seconds")
        val DEFAULT_COUNTRY = stringPreferencesKey("default_country")
        val BD_DIRECT_ENABLED = booleanPreferencesKey("bd_direct_enabled")
        val OVERLAY_DEFAULT = booleanPreferencesKey("overlay_default")
        val AUTO_SCROLL_LOGS = booleanPreferencesKey("auto_scroll_logs")
        val HEARTBEAT_SECONDS = intPreferencesKey("heartbeat_seconds")
    }

    val settingsFlow: Flow<AppSettings> = context.zxGloryDataStore.data.map { prefs ->
        AppSettings(
            backendBaseUrl = prefs[Keys.BACKEND_BASE_URL] ?: AppSettings.DEFAULT_BACKEND_URL,
            bearerToken = prefs[Keys.BEARER_TOKEN] ?: "",
            timeoutSeconds = (prefs[Keys.TIMEOUT_SECONDS] ?: 10).coerceIn(5, 60),
            defaultCountry = RegionCountry.fromCode(prefs[Keys.DEFAULT_COUNTRY] ?: "BD"),
            bdDirectEnabled = prefs[Keys.BD_DIRECT_ENABLED] ?: true,
            overlayDefaultEnabled = prefs[Keys.OVERLAY_DEFAULT] ?: false,
            autoScrollLogs = prefs[Keys.AUTO_SCROLL_LOGS] ?: true,
            heartbeatIntervalSeconds = prefs[Keys.HEARTBEAT_SECONDS] ?: 30
        )
    }

    suspend fun updateBackendConfig(baseUrl: String, bearerToken: String, timeoutSeconds: Int) {
        val normalized = GuildInputValidator.normalizeBaseUrl(baseUrl)
        context.zxGloryDataStore.edit { prefs ->
            prefs[Keys.BACKEND_BASE_URL] = normalized
            prefs[Keys.BEARER_TOKEN] = bearerToken.trim()
            prefs[Keys.TIMEOUT_SECONDS] = timeoutSeconds.coerceIn(5, 60)
        }
    }

    suspend fun updatePreferences(
        defaultCountry: RegionCountry,
        bdDirectEnabled: Boolean,
        overlayDefaultEnabled: Boolean,
        autoScrollLogs: Boolean,
        heartbeatIntervalSeconds: Int
    ) {
        context.zxGloryDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_COUNTRY] = defaultCountry.code
            prefs[Keys.BD_DIRECT_ENABLED] = bdDirectEnabled
            prefs[Keys.OVERLAY_DEFAULT] = overlayDefaultEnabled
            prefs[Keys.AUTO_SCROLL_LOGS] = autoScrollLogs
            prefs[Keys.HEARTBEAT_SECONDS] = heartbeatIntervalSeconds
        }
    }

    suspend fun resetToDefaults() {
        context.zxGloryDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
