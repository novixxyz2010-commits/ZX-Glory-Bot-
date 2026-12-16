package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.RequestHistoryEntity
import com.example.data.local.SettingsRepository
import com.example.data.network.ConnectivityMonitor
import com.example.data.remote.ApiResult
import com.example.data.repository.GloryRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.ConnectionStateLabel
import com.example.domain.model.ConnectionTelemetry
import com.example.domain.model.GuildValidationResult
import com.example.domain.model.LogLevel
import com.example.domain.model.RegionCountry
import com.example.domain.model.RequestPhase
import com.example.domain.model.TerminalLogEntry
import com.example.domain.validation.GuildInputValidator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

data class ErrorNotification(
    val title: String,
    val message: String,
    val detail: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ConsoleUiState(
    val selectedCountry: RegionCountry = RegionCountry.BD,
    val bdDirectActive: Boolean = true,
    val overlayEnabled: Boolean = false,
    val guildIdInput: String = "",
    val guildIdError: String? = null,
    val requestPhase: RequestPhase = RequestPhase.IDLE,
    val liveStatusMessage: String = "Terminal armed • Ready for authorized Guild ID dispatch",
    val lastGuildSummary: String? = null,
    val connectionTelemetry: ConnectionTelemetry = ConnectionTelemetry(),
    val logs: List<TerminalLogEntry> = emptyList(),
    val errorNotification: ErrorNotification? = null,
    val settings: AppSettings = AppSettings(),
    val isPingingBackend: Boolean = false
)

class MainViewModel(
    private val settingsRepository: SettingsRepository,
    private val gloryRepository: GloryRepository,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private companion object {
        // Bounded log buffer keeps RAM overhead predictable on 4GB RAM devices
        const val MAX_TERMINAL_LOGS = 180
    }

    private val logIdGen = AtomicLong(1L)
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _uiState = MutableStateFlow(ConsoleUiState())
    val uiState: StateFlow<ConsoleUiState> = _uiState.asStateFlow()

    val historyList: StateFlow<List<RequestHistoryEntity>> = gloryRepository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private var heartbeatJob: Job? = null
    private var activeSendJob: Job? = null
    private var initializedDefaults = false

    init {
        appendLog(LogLevel.INFO, "ZX GLORY OB56 core initialized [4GB-RAM optimized profile]")
        observeSettingsAndNetwork()
    }

    private fun observeSettingsAndNetwork() {
        viewModelScope.launch {
            combine(
                settingsRepository.settingsFlow,
                connectivityMonitor.isNetworkAvailable
            ) { settings, networkOnline ->
                settings to networkOnline
            }.collect { (settings, networkOnline) ->
                val host = settings.backendBaseUrl.toHttpUrlOrNull()?.host ?: "unconfigured"
                if (!initializedDefaults) {
                    initializedDefaults = true
                    _uiState.update { state ->
                        val effectiveBdDirect =
                            settings.defaultCountry == RegionCountry.BD && settings.bdDirectEnabled
                        state.copy(
                            selectedCountry = settings.defaultCountry,
                            bdDirectActive = effectiveBdDirect,
                            overlayEnabled = settings.overlayDefaultEnabled,
                            settings = settings,
                            connectionTelemetry = state.connectionTelemetry.copy(
                                deviceNetworkOnline = networkOnline,
                                endpointHost = host,
                                state = if (networkOnline) ConnectionStateLabel.CHECKING else ConnectionStateLabel.OFFLINE,
                                statusDetail = if (networkOnline) "Probing $host" else "Device network offline"
                            )
                        )
                    }
                    appendLog(
                        LogLevel.INFO,
                        "Loaded persistent profile: country=${settings.defaultCountry.code}, timeout=${settings.timeoutSeconds}s, host=$host"
                    )
                    restartHeartbeatLoop(settings.heartbeatIntervalSeconds)
                    if (networkOnline) {
                        pingBackendHealth(silent = true)
                    } else {
                        appendLog(LogLevel.WARN, "Device network unavailable. Waiting for connectivity.")
                    }
                } else {
                    _uiState.update { state ->
                        val bdDirect =
                            state.selectedCountry == RegionCountry.BD && settings.bdDirectEnabled
                        state.copy(
                            settings = settings,
                            bdDirectActive = bdDirect,
                            connectionTelemetry = state.connectionTelemetry.copy(
                                deviceNetworkOnline = networkOnline,
                                endpointHost = host,
                                state = if (!networkOnline) ConnectionStateLabel.OFFLINE else state.connectionTelemetry.state,
                                statusDetail = if (!networkOnline) "Device network offline" else state.connectionTelemetry.statusDetail
                            )
                        )
                    }
                    restartHeartbeatLoop(settings.heartbeatIntervalSeconds)
                }
            }
        }
    }

    private fun restartHeartbeatLoop(intervalSec: Int) {
        heartbeatJob?.cancel()
        if (intervalSec <= 0) return
        heartbeatJob = viewModelScope.launch {
            while (true) {
                delay(intervalSec * 1_000L)
                if (connectivityMonitor.isNetworkAvailable.value) {
                    pingBackendHealth(silent = true)
                }
            }
        }
    }

    fun selectCountry(country: RegionCountry) {
        val current = _uiState.value
        val bdDirect = country == RegionCountry.BD && current.settings.bdDirectEnabled
        _uiState.update {
            it.copy(
                selectedCountry = country,
                bdDirectActive = bdDirect,
                liveStatusMessage = "Region node switched to ${country.code} (${country.nodeLabel})"
            )
        }
        appendLog(
            LogLevel.INFO,
            "Region selected: ${country.code} [${country.nodeLabel}] | BD DIRECT=${if (bdDirect) "ACTIVE" else "STANDBY"}"
        )
    }

    fun toggleOverlay(enabled: Boolean) {
        _uiState.update { it.copy(overlayEnabled = enabled) }
        appendLog(
            LogLevel.INFO,
            if (enabled) "In-app OVERLAY HUD activated" else "In-app OVERLAY HUD hidden"
        )
    }

    fun onGuildIdChanged(rawInput: String) {
        val sanitized = GuildInputValidator.sanitizeDigitsOnly(rawInput)
        val validationError = if (sanitized.isEmpty()) {
            null
        } else {
            when (val res = GuildInputValidator.validateGuildId(sanitized)) {
                is GuildValidationResult.Valid -> null
                is GuildValidationResult.Invalid -> res.reason
            }
        }
        _uiState.update {
            it.copy(
                guildIdInput = sanitized,
                guildIdError = validationError,
                errorNotification = if (validationError == null) null else it.errorNotification
            )
        }
    }

    fun loadGuildIdFromHistory(entry: RequestHistoryEntity) {
        val country = RegionCountry.fromCode(entry.countryCode)
        val bdDirect = country == RegionCountry.BD && _uiState.value.settings.bdDirectEnabled
        _uiState.update {
            it.copy(
                guildIdInput = entry.guildId,
                guildIdError = null,
                selectedCountry = country,
                bdDirectActive = bdDirect,
                liveStatusMessage = "Loaded Guild ID ${entry.guildId} (${country.code}) from history"
            )
        }
        appendLog(LogLevel.INFO, "Loaded Guild ID ${entry.guildId} [${country.code}] from history")
    }

    fun sendGuildRequest() {
        val snapshot = _uiState.value
        if (snapshot.requestPhase == RequestPhase.DISPATCHING) return

        _uiState.update {
            it.copy(
                requestPhase = RequestPhase.VALIDATING,
                liveStatusMessage = "Validating Guild ID & secure TLS channel...",
                errorNotification = null
            )
        }

        when (val validation = GuildInputValidator.validateGuildId(snapshot.guildIdInput)) {
            is GuildValidationResult.Invalid -> {
                _uiState.update {
                    it.copy(
                        guildIdError = validation.reason,
                        requestPhase = RequestPhase.ERROR,
                        liveStatusMessage = "Validation failed",
                        errorNotification = ErrorNotification(
                            title = "Input Validation Error",
                            message = validation.reason
                        )
                    )
                }
                appendLog(LogLevel.WARN, "Validation blocked dispatch: ${validation.reason}")
                return
            }
            GuildValidationResult.Valid -> Unit
        }

        if (!connectivityMonitor.checkCurrentConnectivity()) {
            val msg = "No active internet connection detected on device."
            _uiState.update {
                it.copy(
                    requestPhase = RequestPhase.ERROR,
                    liveStatusMessage = "Network offline",
                    connectionTelemetry = it.connectionTelemetry.copy(
                        deviceNetworkOnline = false,
                        state = ConnectionStateLabel.OFFLINE,
                        statusDetail = "Device network offline"
                    ),
                    errorNotification = ErrorNotification(
                        title = "Network Unavailable",
                        message = msg
                    )
                )
            }
            appendLog(LogLevel.ERR, msg)
            return
        }

        val guildId = snapshot.guildIdInput.trim()
        val country = snapshot.selectedCountry
        val bdDirect = snapshot.bdDirectActive
        val overlay = snapshot.overlayEnabled
        val settings = snapshot.settings

        appendLog(
            LogLevel.INFO,
            "Dispatching guild-sync -> Guild=$guildId | Region=${country.code} | BD_DIRECT=$bdDirect | TLS=ON"
        )

        activeSendJob?.cancel()
        activeSendJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    requestPhase = RequestPhase.DISPATCHING,
                    liveStatusMessage = "Transmitting to ${it.connectionTelemetry.endpointHost}..."
                )
            }

            when (
                val result = gloryRepository.submitGuildSync(
                    settings = settings,
                    guildId = guildId,
                    country = country,
                    bdDirectActive = bdDirect,
                    overlayActive = overlay
                )
            ) {
                is ApiResult.Success -> {
                    val data = result.data
                    val summary = buildString {
                        append("Guild ${data.guildId ?: guildId}")
                        data.guildName?.let { append(" ($it)") }
                        data.gloryPoints?.let { append(" • Glory: $it") }
                        data.routeNode?.let { append(" • Node: $it") }
                    }
                    _uiState.update {
                        it.copy(
                            requestPhase = RequestPhase.COMPLETED,
                            liveStatusMessage = "HTTP ${result.httpCode} OK (${result.latencyMs}ms)",
                            lastGuildSummary = summary,
                            errorNotification = null,
                            connectionTelemetry = it.connectionTelemetry.copy(
                                state = ConnectionStateLabel.CONNECTED,
                                latencyMs = result.latencyMs,
                                statusDetail = "Connected • ${result.latencyMs}ms"
                            )
                        )
                    }
                    appendLog(
                        LogLevel.OK,
                        "ACK HTTP ${result.httpCode} in ${result.latencyMs}ms -> ${data.status} ${data.message.orEmpty()}"
                    )
                }

                is ApiResult.Failure -> {
                    val newConnState = when {
                        !connectivityMonitor.checkCurrentConnectivity() -> ConnectionStateLabel.OFFLINE
                        result.httpCode != null -> ConnectionStateLabel.DEGRADED
                        else -> ConnectionStateLabel.OFFLINE
                    }
                    _uiState.update {
                        it.copy(
                            requestPhase = RequestPhase.ERROR,
                            liveStatusMessage = "Dispatch failed (${result.kind.name})",
                            connectionTelemetry = it.connectionTelemetry.copy(
                                state = newConnState,
                                latencyMs = result.latencyMs.takeIf { ms -> ms > 0L },
                                statusDetail = result.kind.name.replace('_', ' ')
                            ),
                            errorNotification = ErrorNotification(
                                title = "Backend Transmission Error",
                                message = result.userMessage,
                                detail = "${result.kind.name}${result.httpCode?.let { code -> " (HTTP $code)" } ?: ""} • ${result.technicalDetail}"
                            )
                        )
                    }
                    appendLog(
                        LogLevel.ERR,
                        "[${result.kind.name}] ${result.userMessage} (${result.technicalDetail})"
                    )
                }
            }
        }
    }

    fun restartSession() {
        activeSendJob?.cancel()
        _uiState.update {
            it.copy(
                requestPhase = RequestPhase.IDLE,
                errorNotification = null,
                liveStatusMessage = "Restarting session & probing backend connection..."
            )
        }
        appendLog(LogLevel.WARN, "Session RESTART triggered by operator")
        pingBackendHealth(silent = false)
    }

    fun clearConsole() {
        _uiState.update {
            it.copy(
                guildIdInput = "",
                guildIdError = null,
                requestPhase = RequestPhase.IDLE,
                lastGuildSummary = null,
                errorNotification = null,
                logs = emptyList(),
                liveStatusMessage = "Terminal cleared • Ready"
            )
        }
        appendLog(LogLevel.INFO, "Terminal buffer cleared. ZX GLORY OB56 ready.")
    }

    fun dismissError() {
        _uiState.update { it.copy(errorNotification = null) }
    }

    fun pingBackendHealth(silent: Boolean = false) {
        if (_uiState.value.isPingingBackend) return
        viewModelScope.launch {
            val current = _uiState.value
            val networkOnline = connectivityMonitor.checkCurrentConnectivity()
            if (!networkOnline) {
                _uiState.update {
                    it.copy(
                        isPingingBackend = false,
                        connectionTelemetry = it.connectionTelemetry.copy(
                            deviceNetworkOnline = false,
                            state = ConnectionStateLabel.OFFLINE,
                            latencyMs = null,
                            statusDetail = "Device network offline"
                        )
                    )
                }
                if (!silent) appendLog(LogLevel.ERR, "Health probe aborted: device network offline.")
                return@launch
            }

            _uiState.update {
                it.copy(
                    isPingingBackend = true,
                    connectionTelemetry = it.connectionTelemetry.copy(
                        deviceNetworkOnline = true,
                        state = ConnectionStateLabel.CHECKING,
                        statusDetail = "Probing endpoint..."
                    )
                )
            }

            val settings = settingsRepository.settingsFlow.first()
            when (val res = gloryRepository.checkHealth(settings, current.selectedCountry)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isPingingBackend = false,
                            liveStatusMessage = if (!silent) "Backend online (${res.latencyMs}ms)" else it.liveStatusMessage,
                            connectionTelemetry = it.connectionTelemetry.copy(
                                state = ConnectionStateLabel.CONNECTED,
                                latencyMs = res.latencyMs,
                                bdDirectAvailable = res.data.bdDirectAvailable,
                                statusDetail = "Connected • ${res.latencyMs}ms"
                            )
                        )
                    }
                    if (!silent) {
                        appendLog(
                            LogLevel.OK,
                            "Health probe OK (${res.latencyMs}ms) | BD_DIRECT_NODE=${res.data.bdDirectAvailable}"
                        )
                    }
                }

                is ApiResult.Failure -> {
                    val connState = if (res.httpCode != null) {
                        ConnectionStateLabel.DEGRADED
                    } else {
                        ConnectionStateLabel.OFFLINE
                    }
                    _uiState.update {
                        it.copy(
                            isPingingBackend = false,
                            liveStatusMessage = if (!silent) "Backend unreachable" else it.liveStatusMessage,
                            connectionTelemetry = it.connectionTelemetry.copy(
                                state = connState,
                                latencyMs = null,
                                bdDirectAvailable = false,
                                statusDetail = res.kind.name.replace('_', ' ')
                            )
                        )
                    }
                    if (!silent) {
                        appendLog(LogLevel.WARN, "Health probe failed: ${res.userMessage}")
                    }
                }
            }
        }
    }

    fun saveBackendConfig(
        baseUrl: String,
        bearerToken: String,
        timeoutSeconds: Int,
        onValidationError: (String) -> Unit,
        onSaved: () -> Unit
    ) {
        val urlError = GuildInputValidator.validateBackendUrl(baseUrl)
        if (urlError != null) {
            onValidationError(urlError)
            return
        }
        viewModelScope.launch {
            settingsRepository.updateBackendConfig(baseUrl, bearerToken, timeoutSeconds)
            appendLog(LogLevel.OK, "Updated secure HTTPS backend endpoint & timeout (${timeoutSeconds}s)")
            onSaved()
            pingBackendHealth(silent = false)
        }
    }

    fun savePreferences(
        defaultCountry: RegionCountry,
        bdDirectEnabled: Boolean,
        overlayDefaultEnabled: Boolean,
        autoScrollLogs: Boolean,
        heartbeatIntervalSeconds: Int
    ) {
        viewModelScope.launch {
            settingsRepository.updatePreferences(
                defaultCountry = defaultCountry,
                bdDirectEnabled = bdDirectEnabled,
                overlayDefaultEnabled = overlayDefaultEnabled,
                autoScrollLogs = autoScrollLogs,
                heartbeatIntervalSeconds = heartbeatIntervalSeconds
            )
            appendLog(LogLevel.INFO, "Saved terminal preferences")
        }
    }

    fun resetSettingsToDefaults() {
        viewModelScope.launch {
            settingsRepository.resetToDefaults()
            appendLog(LogLevel.WARN, "All settings reset to secure defaults")
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            gloryRepository.deleteHistoryEntry(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            gloryRepository.clearHistory()
            appendLog(LogLevel.INFO, "Cleared persistent request history")
        }
    }

    fun formatLogsForClipboard(): String =
        _uiState.value.logs.joinToString("\n") { "[${it.timestamp}] [${it.level.tag}] ${it.message}" }

    private fun appendLog(level: LogLevel, message: String) {
        val entry = TerminalLogEntry(
            id = logIdGen.getAndIncrement(),
            timestamp = timeFormatter.format(Date()),
            level = level,
            message = message
        )
        _uiState.update { current ->
            val updated = (current.logs + entry).takeLast(MAX_TERMINAL_LOGS)
            current.copy(logs = updated)
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val gloryRepository: GloryRepository,
        private val connectivityMonitor: ConnectivityMonitor
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                settingsRepository = settingsRepository,
                gloryRepository = gloryRepository,
                connectivityMonitor = connectivityMonitor
            ) as T
        }
    }
}
