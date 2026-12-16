package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.ConnectionStateLabel
import com.example.domain.model.ConnectionTelemetry
import com.example.domain.model.RequestPhase
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.CyberYellowSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ErrorNotification

@Composable
fun PulsingStatusDot(
    color: androidx.compose.ui.graphics.Color,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "led_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (animate) 0.3f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = modifier
            .size(9.dp)
            .alpha(pulseAlpha)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun ConnectionStatusPill(
    telemetry: ConnectionTelemetry,
    isPinging: Boolean,
    onProbeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accentColor, bgColor, label) = when (telemetry.state) {
        ConnectionStateLabel.CONNECTED -> Triple(
            EmeraldOnline,
            EmeraldSurface,
            telemetry.latencyMs?.let { "ONLINE ${it}ms" } ?: "ONLINE"
        )
        ConnectionStateLabel.CHECKING -> Triple(
            NeonCyan,
            NavySurfaceElevated,
            "PROBING"
        )
        ConnectionStateLabel.DEGRADED -> Triple(
            CyberYellow,
            CyberYellowSurface,
            "DEGRADED"
        )
        ConnectionStateLabel.OFFLINE -> Triple(
            CrimsonError,
            CrimsonSurface,
            if (telemetry.deviceNetworkOnline) "UNREACHABLE" else "OFFLINE"
        )
    }

    val animatedBorder by animateColorAsState(targetValue = accentColor.copy(alpha = 0.65f), label = "pill_border")

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("connection_status_pill")
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isPinging, onClick = onProbeClick),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, animatedBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PulsingStatusDot(
                color = accentColor,
                animate = telemetry.state == ConnectionStateLabel.CONNECTED || isPinging
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = "Probe backend connection",
                tint = accentColor.copy(alpha = 0.85f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun BdDirectStatusBadge(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (active) EmeraldOnline else CyberYellow
    val bg = if (active) EmeraldSurface else CyberYellowSurface
    val statusText = if (active) "BD DIRECT: ON" else "BD DIRECT: STANDBY"

    Surface(
        modifier = modifier.testTag("bd_direct_badge"),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PulsingStatusDot(color = color, animate = active)
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LiveRequestStatusBar(
    phase: RequestPhase,
    statusMessage: String,
    lastGuildSummary: String?,
    modifier: Modifier = Modifier
) {
    val phaseColor = when (phase) {
        RequestPhase.IDLE -> TextSecondary
        RequestPhase.VALIDATING -> CyberYellow
        RequestPhase.DISPATCHING -> NeonCyan
        RequestPhase.COMPLETED -> EmeraldOnline
        RequestPhase.ERROR -> CrimsonError
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_request_status"),
        shape = RoundedCornerShape(10.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PulsingStatusDot(
                        color = phaseColor,
                        animate = phase == RequestPhase.DISPATCHING || phase == RequestPhase.VALIDATING
                    )
                    Text(
                        text = "STATUS // ${phase.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = phaseColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "TLS 1.2+",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!lastGuildSummary.isNullOrBlank()) {
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = lastGuildSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldOnline,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (phase == RequestPhase.DISPATCHING || phase == RequestPhase.VALIDATING) {
                Spacer(modifier = Modifier.size(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp)),
                    color = phaseColor,
                    trackColor = NavyBorder
                )
            }
        }
    }
}

@Composable
fun ErrorNotificationBanner(
    error: ErrorNotification?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = error != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        error?.let { err ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("error_banner"),
                shape = RoundedCornerShape(10.dp),
                color = CrimsonSurface,
                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error indicator",
                            tint = CrimsonError,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = err.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrimsonError,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss error notification",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = err.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    if (!err.detail.isNullOrBlank()) {
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = err.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onRetry,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = CyberYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RETRY",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberYellow
                            )
                        }
                    }
                }
            }
        }
    }
}
