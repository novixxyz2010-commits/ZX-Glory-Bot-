package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.LogLevel
import com.example.domain.model.TerminalLogEntry
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyBorderBright
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TerminalVoid
import com.example.ui.theme.TextMuted

@Composable
fun TerminalLogWindow(
    logs: List<TerminalLogEntry>,
    autoScroll: Boolean,
    onCopyLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    LaunchedEffect(logs.size, autoScroll) {
        if (autoScroll && logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("logs_window"),
        shape = RoundedCornerShape(12.dp),
        color = TerminalVoid,
        border = BorderStroke(1.dp, NavyBorderBright)
    ) {
        Column {
            // Terminal header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavySurface)
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "LOGS // STREAM (${logs.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onCopyLogs,
                    modifier = Modifier.testTag("copy_logs_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy terminal logs",
                        tint = CyberYellow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Terminal viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "root@zx-ob56:~$ awaiting commands_",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = NeonCyan.copy(alpha = 0.7f)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(items = logs, key = { it.id }) { entry ->
                            val levelColor = when (entry.level) {
                                LogLevel.INFO -> NeonCyan
                                LogLevel.OK -> EmeraldOnline
                                LogLevel.WARN -> CyberYellow
                                LogLevel.ERR -> CrimsonError
                            }
                            val msgColor = when (entry.level) {
                                LogLevel.ERR -> CrimsonError
                                LogLevel.WARN -> CyberYellow
                                LogLevel.OK -> EmeraldOnline
                                LogLevel.INFO -> NeonCyan.copy(alpha = 0.92f)
                            }
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = TextMuted)) {
                                        append("[${entry.timestamp}] ")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = levelColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append("[${entry.level.tag}] ")
                                    }
                                    withStyle(SpanStyle(color = msgColor)) {
                                        append(entry.message)
                                    }
                                },
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                        item(key = "terminal_prompt_cursor") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "zx-ob56> ",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.5.sp,
                                    color = EmeraldOnline
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(width = 7.dp, height = 13.dp)
                                        .alpha(cursorAlpha)
                                        .background(NeonCyan)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
