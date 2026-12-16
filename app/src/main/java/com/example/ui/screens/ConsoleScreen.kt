package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.RequestHistoryEntity
import com.example.domain.model.RegionCountry
import com.example.domain.model.RequestPhase
import com.example.ui.components.BdDirectStatusBadge
import com.example.ui.components.ErrorNotificationBanner
import com.example.ui.components.LiveRequestStatusBar
import com.example.ui.components.TerminalLogWindow
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.CyberYellowSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyBorderBright
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSurface
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ConsoleUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConsoleScreen(
    uiState: ConsoleUiState,
    recentHistory: List<RequestHistoryEntity>,
    onCountrySelected: (RegionCountry) -> Unit,
    onOverlayToggled: (Boolean) -> Unit,
    onGuildIdChanged: (String) -> Unit,
    onSendClicked: () -> Unit,
    onRestartClicked: () -> Unit,
    onClearClicked: () -> Unit,
    onDismissError: () -> Unit,
    onFormatLogsForClipboard: () -> String,
    onShowSnackbar: (String) -> Unit,
    onLoadHistoryEntry: (RequestHistoryEntity) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val isDispatching = uiState.requestPhase == RequestPhase.DISPATCHING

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
            // 1. Region Selection + BD DIRECT Status + OVERLAY Option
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
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "REGION & ROUTING",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan
                            )
                        }
                        BdDirectStatusBadge(active = uiState.bdDirectActive)
                    }

                    // Country Segmented Buttons: BD / IND
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RegionCountry.entries.forEach { country ->
                            val selected = uiState.selectedCountry == country
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag(
                                        if (country == RegionCountry.BD) "country_bd_chip" else "country_ind_chip"
                                    )
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onCountrySelected(country) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) NeonCyanSurface else NavySurfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) NeonCyan else NavyBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = country.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) NeonCyan else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• ${country.nodeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) CyberYellow else TextMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // OVERLAY Toggle Row
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = NavySurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (uiState.overlayEnabled) NeonCyan.copy(alpha = 0.55f) else NavyBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = if (uiState.overlayEnabled) NeonCyan else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "OVERLAY HUD",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (uiState.overlayEnabled) NeonCyan else TextPrimary
                                    )
                                    Text(
                                        text = if (uiState.overlayEnabled) "Floating telemetry HUD visible" else "Tap to enable in-app telemetry HUD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.overlayEnabled,
                                onCheckedChange = onOverlayToggled,
                                modifier = Modifier.testTag("overlay_switch"),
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
            }

            // 2. Guild ID Input + Validation + SEND / RESTART / CLEAR Actions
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
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = CyberYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "GUILD ID TARGET",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberYellow
                            )
                        }
                        Text(
                            text = "${uiState.guildIdInput.length}/12 DIGITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.guildIdInput.length >= 8) EmeraldOnline else TextMuted
                        )
                    }

                    OutlinedTextField(
                        value = uiState.guildIdInput,
                        onValueChange = onGuildIdChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guild_id_input"),
                        singleLine = true,
                        enabled = !isDispatching,
                        placeholder = {
                            Text(
                                text = "e.g. 3048291045 (8–12 digits)",
                                fontFamily = JetBrainsMonoFamily,
                                color = TextMuted
                            )
                        },
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            color = NeonCyan
                        ),
                        isError = uiState.guildIdError != null,
                        supportingText = {
                            val helper = uiState.guildIdError
                                ?: "Numeric Free Fire Guild ID validated locally before dispatch"
                            Text(
                                text = helper,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.guildIdError != null) CrimsonError else TextSecondary
                            )
                        },
                        trailingIcon = {
                            if (uiState.guildIdInput.isNotEmpty()) {
                                IconButton(onClick = { onGuildIdChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Clear Guild ID input",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                keyboard?.hide()
                                onSendClicked()
                            }
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = NavyBorderBright,
                            errorBorderColor = CrimsonError,
                            focusedContainerColor = TerminalBlack,
                            unfocusedContainerColor = TerminalBlack,
                            cursorColor = NeonCyan
                        )
                    )

                    // Action Buttons: SEND, RESTART, CLEAR
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                keyboard?.hide()
                                onSendClicked()
                            },
                            enabled = !isDispatching,
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("send_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = TerminalBlack,
                                disabledContainerColor = NeonCyan.copy(alpha = 0.35f)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            if (isDispatching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = TerminalBlack
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDispatching) "SENDING" else "SEND",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                keyboard?.hide()
                                onRestartClicked()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("restart_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = CyberYellow,
                                containerColor = CyberYellowSurface.copy(alpha = 0.45f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "RESTART",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                keyboard?.hide()
                                onClearClicked()
                            },
                            modifier = Modifier
                                .weight(0.95f)
                                .heightIn(min = 48.dp)
                                .testTag("clear_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NavyBorderBright),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextPrimary,
                                containerColor = NavySurfaceElevated
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CLEAR",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 3. Live Request Status & Error Notifications
            LiveRequestStatusBar(
                phase = uiState.requestPhase,
                statusMessage = uiState.liveStatusMessage,
                lastGuildSummary = uiState.lastGuildSummary
            )

            ErrorNotificationBanner(
                error = uiState.errorNotification,
                onRetry = onSendClicked,
                onDismiss = onDismissError
            )

            // 4. LOGS Terminal Window
            TerminalLogWindow(
                logs = uiState.logs,
                autoScroll = uiState.settings.autoScrollLogs,
                onCopyLogs = {
                    clipboard.setText(AnnotatedString(onFormatLogsForClipboard()))
                    onShowSnackbar("Terminal logs copied to clipboard")
                }
            )

            // 5. Recent Request History Preview Card
            RecentHistoryPreviewCard(
                entries = recentHistory.take(3),
                onSelectEntry = { entry ->
                    onLoadHistoryEntry(entry)
                    onShowSnackbar("Loaded Guild ID ${entry.guildId}")
                },
                onViewAll = onNavigateToHistory
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RecentHistoryPreviewCard(
    entries: List<RequestHistoryEntity>,
    onSelectEntry: (RequestHistoryEntity) -> Unit,
    onViewAll: () -> Unit
) {
    val timeFormatter = SimpleDateFormat("MM/dd HH:mm", Locale.US)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_history_card"),
        shape = RoundedCornerShape(14.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "RECENT HISTORY",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                }
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("view_all_history_button")
                ) {
                    Text(
                        text = "VIEW ALL >",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberYellow
                    )
                }
            }

            if (entries.isEmpty()) {
                Text(
                    text = "No requests dispatched yet. Enter a Guild ID and tap SEND.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    entries.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectEntry(item) },
                            shape = RoundedCornerShape(10.dp),
                            color = NavySurfaceElevated,
                            border = BorderStroke(1.dp, NavyBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (item.success) Icons.Default.CheckCircle else Icons.Default.Error,
                                        contentDescription = null,
                                        tint = if (item.success) EmeraldOnline else CrimsonError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${item.guildId} • ${item.countryCode}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = item.statusSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (item.success) EmeraldSurface else NavySurface
                                ) {
                                    Text(
                                        text = timeFormatter.format(Date(item.timestampMillis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
