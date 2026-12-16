package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.components.HudOverlayPanel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ConsoleScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CyberYellow
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSurface
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopDestinations = listOf(
    NavDestinationItem(
        route = ZXGloryRoutes.CONSOLE,
        label = "Console",
        selectedIcon = Icons.Filled.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
        testTag = "nav_console"
    ),
    NavDestinationItem(
        route = ZXGloryRoutes.HISTORY,
        label = "History",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    NavDestinationItem(
        route = ZXGloryRoutes.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    ),
    NavDestinationItem(
        route = ZXGloryRoutes.ABOUT,
        label = "About",
        selectedIcon = Icons.Filled.Info,
        unselectedIcon = Icons.Outlined.Info,
        testTag = "nav_about"
    )
)

@Composable
fun ZXGloryAppShell(
    viewModel: MainViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ZXGloryRoutes.SPLASH
    val showChrome = currentRoute != ZXGloryRoutes.SPLASH

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showSnackbar: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ZXGloryRoutes.CONSOLE) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalBlack)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = TerminalBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (showChrome) {
                    Surface(
                        color = NavySurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "ZX GLORY",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = NeonCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = TerminalBlack,
                                            border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.65f))
                                        ) {
                                            Text(
                                                text = "OB56",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberYellow,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = uiState.connectionTelemetry.endpointHost.ifBlank { "authorized backend" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }

                                ConnectionStatusPill(
                                    telemetry = uiState.connectionTelemetry,
                                    isPinging = uiState.isPingingBackend,
                                    onProbeClick = { viewModel.pingBackendHealth(silent = false) }
                                )
                            }
                            HorizontalDivider(color = NavyBorder, thickness = 1.dp)
                        }
                    }
                }
            },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    Surface(color = NavySurface) {
                        Column {
                            HorizontalDivider(color = NavyBorder, thickness = 1.dp)
                            NavigationBar(
                                containerColor = NavySurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                TopDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        modifier = Modifier.testTag(dest.testTag),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = NeonCyanSurface,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useNavRail) {
                    NavigationRail(
                        containerColor = NavySurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.size(8.dp))
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyanSurface,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(NavyBorder)
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ZXGloryRoutes.SPLASH,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ZXGloryRoutes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    navController.navigate(ZXGloryRoutes.CONSOLE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(ZXGloryRoutes.CONSOLE) {
                            ConsoleScreen(
                                uiState = uiState,
                                recentHistory = historyList,
                                onCountrySelected = viewModel::selectCountry,
                                onOverlayToggled = viewModel::toggleOverlay,
                                onGuildIdChanged = viewModel::onGuildIdChanged,
                                onSendClicked = viewModel::sendGuildRequest,
                                onRestartClicked = viewModel::restartSession,
                                onClearClicked = viewModel::clearConsole,
                                onDismissError = viewModel::dismissError,
                                onFormatLogsForClipboard = viewModel::formatLogsForClipboard,
                                onShowSnackbar = showSnackbar,
                                onLoadHistoryEntry = viewModel::loadGuildIdFromHistory,
                                onNavigateToHistory = { navigateToTab(ZXGloryRoutes.HISTORY) }
                            )
                        }

                        composable(ZXGloryRoutes.HISTORY) {
                            HistoryScreen(
                                historyList = historyList,
                                onLoadEntryIntoConsole = { entry ->
                                    viewModel.loadGuildIdFromHistory(entry)
                                    navigateToTab(ZXGloryRoutes.CONSOLE)
                                    showSnackbar("Loaded Guild ID ${entry.guildId}")
                                },
                                onDeleteEntry = viewModel::deleteHistoryEntry,
                                onClearAllHistory = viewModel::clearHistory
                            )
                        }

                        composable(ZXGloryRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = uiState.settings,
                                onSaveBackendConfig = viewModel::saveBackendConfig,
                                onSavePreferences = viewModel::savePreferences,
                                onResetDefaults = viewModel::resetSettingsToDefaults,
                                onShowSnackbar = showSnackbar
                            )
                        }

                        composable(ZXGloryRoutes.ABOUT) {
                            AboutScreen()
                        }
                    }

                    // Floating In-App HUD Overlay (when toggled ON)
                    if (showChrome) {
                        HudOverlayPanel(
                            visible = uiState.overlayEnabled,
                            uiState = uiState,
                            onCloseOverlay = { viewModel.toggleOverlay(false) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
