package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.ConnectionStateLabel
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ConsoleUiState

/**
 * In-app tactical floating HUD overlay. Operates strictly within the app window
 * without requiring sensitive SYSTEM_ALERT_WINDOW permissions.
 */
@Composable
fun HudOverlayPanel(
    visible: Boolean,
    uiState: ConsoleUiState,
    onCloseOverlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        val connColor = when (uiState.connectionTelemetry.state) {
            ConnectionStateLabel.CONNECTED -> EmeraldOnline
            ConnectionStateLabel.CHECKING -> NeonCyan
            ConnectionStateLabel.DEGRADED -> CyberYellow
            ConnectionStateLabel.OFFLINE -> CrimsonError
        }
        Surface(
            modifier = Modifier
                .widthIn(min = 210.dp, max = 280.dp)
                .testTag("hud_overlay_panel"),
            shape = RoundedCornerShape(12.dp),
            color = NavySurface.copy(alpha = 0.94f),
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "HUD OVERLAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onCloseOverlay) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close overlay HUD",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PulsingStatusDot(color = connColor, animate = true)
                    Text(
                        text = "${uiState.selectedCountry.code} • ${if (uiState.bdDirectActive) "BD DIRECT" else "STANDARD"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.bdDirectActive) EmeraldOnline else CyberYellow
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = "ID: ${uiState.guildIdInput.ifBlank { "--------" }}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Text(
                    text = "PHASE: ${uiState.requestPhase.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
