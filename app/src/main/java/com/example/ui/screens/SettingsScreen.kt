package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppSettings
import com.example.domain.model.RegionCountry
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyBorderBright
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSurface
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSaveBackendConfig: (
        baseUrl: String,
        bearerToken: String,
        timeoutSeconds: Int,
        onValidationError: (String) -> Unit,
        onSaved: () -> Unit
    ) -> Unit,
    onSavePreferences: (
        defaultCountry: RegionCountry,
        bdDirectEnabled: Boolean,
        overlayDefaultEnabled: Boolean,
        autoScrollLogs: Boolean,
        heartbeatIntervalSeconds: Int
    ) -> Unit,
    onResetDefaults: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var baseUrl by remember { mutableStateOf(settings.backendBaseUrl) }
    var bearerToken by remember { mutableStateOf(settings.bearerToken) }
    var timeoutSeconds by remember { mutableIntStateOf(settings.timeoutSeconds) }
    var showToken by remember { mutableStateOf(false) }
    var urlError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(settings) {
        baseUrl = settings.backendBaseUrl
        bearerToken = settings.bearerToken
        timeoutSeconds = settings.timeoutSeconds
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Backend Configuration Section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AUTHORIZED BACKEND",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan
                        )
                    }

                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = {
                            baseUrl = it
                            urlError = null
                        },
                        label = { Text("HTTPS Base Endpoint URL") },
                        singleLine = true,
                        isError = urlError != null,
                        supportingText = {
                            Text(
                                text = urlError ?: "TLS/HTTPS strictly enforced (cleartext disabled)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (urlError != null) CrimsonError else TextSecondary
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_base_url_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = NavyBorderBright,
                            errorBorderColor = CrimsonError,
                            focusedContainerColor = TerminalBlack,
                            unfocusedContainerColor = TerminalBlack
                        )
                    )

                    OutlinedTextField(
                        value = bearerToken,
                        onValueChange = { bearerToken = it },
                        label = { Text("Bearer Auth Token (Optional)") },
                        singleLine = true,
                        visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showToken = !showToken }) {
                                Icon(
                                    imageVector = if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle token visibility",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = CyberYellow,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_token_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = NavyBorderBright,
                            focusedContainerColor = TerminalBlack,
                            unfocusedContainerColor = TerminalBlack
                        )
                    )

                    Text(
                        text = "NETWORK TIMEOUT",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberYellow
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { sec ->
                            val selected = timeoutSeconds == sec
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { timeoutSeconds = sec },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) NeonCyanSurface else NavySurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) NeonCyan else NavyBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${sec}s",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) NeonCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveBackendConfig(
                                baseUrl,
                                bearerToken,
                                timeoutSeconds,
                                { err -> urlError = err },
                                { onShowSnackbar("Backend configuration saved") }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_backend_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = TerminalBlack
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SAVE & TEST CONNECTION",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Terminal Preferences Section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = CyberYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "TERMINAL PREFERENCES",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberYellow
                        )
                    }

                    Text(
                        text = "DEFAULT REGION",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RegionCountry.entries.forEach { region ->
                            val selected = settings.defaultCountry == region
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onSavePreferences(
                                            region,
                                            settings.bdDirectEnabled,
                                            settings.overlayDefaultEnabled,
                                            settings.autoScrollLogs,
                                            settings.heartbeatIntervalSeconds
                                        )
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) NeonCyanSurface else NavySurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) NeonCyan else NavyBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${region.code} (${region.displayName})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) NeonCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    SettingsSwitchRow(
                        title = "BD DIRECT Routing",
                        subtitle = "Activate direct telemetry flag when BD region is selected",
                        checked = settings.bdDirectEnabled,
                        onCheckedChange = { enabled ->
                            onSavePreferences(
                                settings.defaultCountry,
                                enabled,
                                settings.overlayDefaultEnabled,
                                settings.autoScrollLogs,
                                settings.heartbeatIntervalSeconds
                            )
                        }
                    )

                    SettingsSwitchRow(
                        title = "Enable OVERLAY HUD on Launch",
                        subtitle = "Show floating in-app telemetry HUD automatically",
                        checked = settings.overlayDefaultEnabled,
                        onCheckedChange = { enabled ->
                            onSavePreferences(
                                settings.defaultCountry,
                                settings.bdDirectEnabled,
                                enabled,
                                settings.autoScrollLogs,
                                settings.heartbeatIntervalSeconds
                            )
                        }
                    )

                    SettingsSwitchRow(
                        title = "Auto-Scroll Terminal Logs",
                        subtitle = "Keep newest log line pinned in LOGS viewport",
                        checked = settings.autoScrollLogs,
                        onCheckedChange = { enabled ->
                            onSavePreferences(
                                settings.defaultCountry,
                                settings.bdDirectEnabled,
                                settings.overlayDefaultEnabled,
                                enabled,
                                settings.heartbeatIntervalSeconds
                            )
                        }
                    )

                    Text(
                        text = "CONNECTION HEARTBEAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "OFF", 15 to "15s", 30 to "30s", 60 to "60s").forEach { (sec, label) ->
                            val selected = settings.heartbeatIntervalSeconds == sec
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onSavePreferences(
                                            settings.defaultCountry,
                                            settings.bdDirectEnabled,
                                            settings.overlayDefaultEnabled,
                                            settings.autoScrollLogs,
                                            sec
                                        )
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) NeonCyanSurface else NavySurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) NeonCyan else NavyBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) NeonCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onResetDefaults()
                            onShowSnackbar("Settings reset to defaults")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reset_settings_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError)
                    ) {
                        Text(
                            text = "RESET ALL SETTINGS",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // API Contract Reference Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = TerminalVoid,
                border = BorderStroke(1.dp, NavyBorderBright)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "BACKEND API CONTRACT (HTTPS)",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldOnline
                    )
                    Text(
                        text = "GET  /v1/health?country=BD|IND\nPOST /v1/guild/glory-sync\n{ \"guild_id\": \"...\", \"country\": \"BD\", \"bd_direct\": true, \"overlay_mode\": false, \"client_build\": \"ZX_GLORY_OB56\" }",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TerminalBlack,
                    checkedTrackColor = NeonCyan,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = NavySurface
                )
            )
        }
    }
}
