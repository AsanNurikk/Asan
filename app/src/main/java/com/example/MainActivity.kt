package com.example

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.VpnStatus
import com.example.ui.AsanVpnViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplitTunnelScreen
import com.example.ui.theme.AsanVpnTheme
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.VoidSurface

const val ROUTE_HOME = "home"
const val ROUTE_SERVERS = "servers"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_SPLIT_TUNNEL = "split_tunnel"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            AsanVpnTheme {
                AsanVpnApp()
            }
        }
    }
}

@Composable
fun AsanVpnApp(
    viewModel: AsanVpnViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.language) { stringsFor(uiState.language) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }
    var autoConnectHandled by remember { mutableStateOf(false) }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startTunnel(context)
        } else {
            viewModel.showPermissionDeniedBanner()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        // Proceed with VPN connection regardless of notification preference
        val prepareIntent = viewModel.prepareVpnIntent(context)
        if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            viewModel.startTunnel(context)
        }
    }

    val triggerConnect: () -> Unit = {
        val status = uiState.telemetry.status
        if (status == VpnStatus.CONNECTED || status == VpnStatus.CONNECTING) {
            viewModel.stopTunnel(context)
        } else {
            val needsNotificationPrompt = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED

            if (needsNotificationPrompt) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                val prepareIntent = viewModel.prepareVpnIntent(context)
                if (prepareIntent != null) {
                    vpnPermissionLauncher.launch(prepareIntent)
                } else {
                    viewModel.startTunnel(context)
                }
            }
        }
    }

    LaunchedEffect(uiState.autoConnectOnLaunch) {
        if (!autoConnectHandled && uiState.autoConnectOnLaunch) {
            autoConnectHandled = true
            if (uiState.telemetry.status == VpnStatus.DISCONNECTED &&
                viewModel.prepareVpnIntent(context) == null
            ) {
                viewModel.startTunnel(context)
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        val showChrome = currentRoute != ROUTE_SPLIT_TUNNEL

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
        ) {
            val isWideScreen = maxWidth >= 720.dp

            val navigateToTab: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showChrome && !isWideScreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VoidSurface)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
                            NavigationBar(
                                containerColor = VoidSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                NavItem(
                                    selected = currentRoute == ROUTE_HOME,
                                    onClick = { navigateToTab(ROUTE_HOME) },
                                    selectedIcon = Icons.Rounded.Shield,
                                    unselectedIcon = Icons.Outlined.Shield,
                                    label = strings.navHome,
                                    tag = "nav_home",
                                )
                                NavItem(
                                    selected = currentRoute == ROUTE_SERVERS,
                                    onClick = { navigateToTab(ROUTE_SERVERS) },
                                    selectedIcon = Icons.Rounded.Public,
                                    unselectedIcon = Icons.Outlined.Public,
                                    label = strings.navServers,
                                    tag = "nav_servers",
                                )
                                NavItem(
                                    selected = currentRoute == ROUTE_SETTINGS,
                                    onClick = { navigateToTab(ROUTE_SETTINGS) },
                                    selectedIcon = Icons.Rounded.Settings,
                                    unselectedIcon = Icons.Outlined.Settings,
                                    label = strings.navSettings,
                                    tag = "nav_settings",
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showChrome && isWideScreen) {
                        NavigationRail(
                            containerColor = VoidSurface,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            RailItem(
                                selected = currentRoute == ROUTE_HOME,
                                onClick = { navigateToTab(ROUTE_HOME) },
                                selectedIcon = Icons.Rounded.Shield,
                                unselectedIcon = Icons.Outlined.Shield,
                                label = strings.navHome,
                                tag = "nav_home",
                            )
                            RailItem(
                                selected = currentRoute == ROUTE_SERVERS,
                                onClick = { navigateToTab(ROUTE_SERVERS) },
                                selectedIcon = Icons.Rounded.Public,
                                unselectedIcon = Icons.Outlined.Public,
                                label = strings.navServers,
                                tag = "nav_servers",
                            )
                            RailItem(
                                selected = currentRoute == ROUTE_SETTINGS,
                                onClick = { navigateToTab(ROUTE_SETTINGS) },
                                selectedIcon = Icons.Rounded.Settings,
                                unselectedIcon = Icons.Outlined.Settings,
                                label = strings.navSettings,
                                tag = "nav_settings",
                            )
                        }
                        VerticalDivider(thickness = 1.dp, color = HairlineBorder)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars.takeIf { !showChrome } ?: WindowInsets(0)),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars),
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onToggleConnection = triggerConnect,
                                    onOpenServers = { navigateToTab(ROUTE_SERVERS) },
                                    onCycleLanguage = viewModel::cycleLanguage,
                                    onRefreshIp = viewModel::refreshPublicIp,
                                )
                            }
                            composable(ROUTE_SERVERS) {
                                ServersScreen(
                                    uiState = uiState,
                                    onSelectServer = { serverId ->
                                        viewModel.selectServer(context, serverId)
                                        navigateToTab(ROUTE_HOME)
                                    },
                                    onSelectRegion = viewModel::setRegionFilter,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onRefreshPings = viewModel::refreshPings,
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onToggleAdShield = { enabled ->
                                        viewModel.toggleAdShield(context, enabled)
                                    },
                                    onToggleAutoConnect = viewModel::setAutoConnect,
                                    onOpenSplitTunneling = {
                                        viewModel.loadInstalledApps()
                                        navController.navigate(ROUTE_SPLIT_TUNNEL)
                                    },
                                )
                            }
                            composable(ROUTE_SPLIT_TUNNEL) {
                                SplitTunnelScreen(
                                    uiState = uiState,
                                    onToggleApp = { pkg ->
                                        viewModel.toggleExcludedApp(context, pkg)
                                    },
                                    onSearchChange = viewModel::setAppSearchQuery,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.NavItem(
    selected: Boolean,
    onClick: () -> Unit,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        icon = {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = CrimsonBright,
            selectedTextColor = PureWhite,
            indicatorColor = CrimsonContainer,
            unselectedIconColor = MutedSlate,
            unselectedTextColor = SoftSteel,
        ),
    )
}

@Composable
private fun RailItem(
    selected: Boolean,
    onClick: () -> Unit,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
) {
    NavigationRailItem(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        icon = {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        },
        colors = NavigationRailItemDefaults.colors(
            selectedIconColor = CrimsonBright,
            selectedTextColor = PureWhite,
            indicatorColor = CrimsonContainer,
            unselectedIconColor = MutedSlate,
            unselectedTextColor = SoftSteel,
        ),
    )
}
