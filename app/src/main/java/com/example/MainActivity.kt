package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.notifications.NotificationHelper
import com.example.data.shortcuts.ShortcutHelper
import com.example.domain.model.AppRoute
import com.example.ui.components.AddCloneSlotDialog
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.NotificationsInboxScreen
import com.example.ui.screens.SamsungGuideScreen
import com.example.ui.screens.SimpleClonesHomeScreen
import com.example.ui.screens.WorkProfileScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.MultiBusinessClonerTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    private val pendingRouteState = mutableStateOf<String?>(null)
    private val pendingSlotIdState = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )
        handleIncomingIntent(intent)
        setContent {
            MultiBusinessClonerTheme {
                MultiBusinessClonerApp(
                    openRouteOnLaunch = pendingRouteState.value,
                    openSlotIdOnLaunch = pendingSlotIdState.value,
                    onRouteConsumed = { pendingRouteState.value = null },
                    onSlotConsumed = { pendingSlotIdState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        intent.getStringExtra("open_route")?.let { pendingRouteState.value = it }
        val slotId = intent.getLongExtra(ShortcutHelper.EXTRA_SLOT_ID, -1L)
        if (slotId > 0L) {
            pendingSlotIdState.value = slotId
        }
    }
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    NavDestination(
        route = AppRoute.ACCOUNTS,
        label = "Clones",
        selectedIcon = Icons.Rounded.Widgets,
        unselectedIcon = Icons.Outlined.Widgets,
        testTag = "nav_clones"
    ),
    NavDestination(
        route = AppRoute.NOTIFICATIONS_INBOX,
        label = "Alerts",
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        testTag = "nav_alerts"
    )
)

@Composable
fun MultiBusinessClonerApp(
    openRouteOnLaunch: String? = null,
    openSlotIdOnLaunch: Long? = null,
    onRouteConsumed: () -> Unit = {},
    onSlotConsumed: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showAccountDialog by viewModel.showAddAccountDialog.collectAsStateWithLifecycle()
    val editingAccount by viewModel.editingAccount.collectAsStateWithLifecycle()
    val slotLaunchIssue by viewModel.slotLaunchIssue.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.ACCOUNTS
    val showTopLevelNav = topLevelDestinations.any { it.route == currentRoute }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshNotificationAccessStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(openRouteOnLaunch) {
        if (openRouteOnLaunch == AppRoute.NOTIFICATIONS_INBOX) {
            navController.navigateTopLevel(AppRoute.NOTIFICATIONS_INBOX)
            onRouteConsumed()
        }
    }

    LaunchedEffect(openSlotIdOnLaunch) {
        if (openSlotIdOnLaunch != null && openSlotIdOnLaunch > 0L) {
            viewModel.openSlotById(openSlotIdOnLaunch)
            onSlotConsumed()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail && showTopLevelNav) {
                    NavigationBar(
                        containerColor = SurfaceCard,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val badgeCount = if (dest.route == AppRoute.NOTIFICATIONS_INBOX) {
                                uiState.unreadNotificationsCount
                            } else {
                                0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navController.navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        badgeCount = badgeCount
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = NavyDeep,
                                    indicatorColor = ElectricBlueSoft,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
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
                if (useRail && showTopLevelNav) {
                    NavigationRail(
                        containerColor = SurfaceCard,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val badgeCount = if (dest.route == AppRoute.NOTIFICATIONS_INBOX) {
                                uiState.unreadNotificationsCount
                            } else {
                                0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navController.navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        badgeCount = badgeCount
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = NavyDeep,
                                    indicatorColor = ElectricBlueSoft,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.ACCOUNTS,
                        enterTransition = { fadeIn(tween(110)) },
                        exitTransition = { fadeOut(tween(80)) },
                        popEnterTransition = { EnterTransition.None },
                        popExitTransition = { ExitTransition.None }
                    ) {
                        composable(AppRoute.ACCOUNTS) {
                            SimpleClonesHomeScreen(
                                uiState = uiState,
                                onAddSlot = { viewModel.openAddAccountDialog() },
                                onOpenSlot = viewModel::openSlot,
                                onEditSlot = viewModel::openEditAccountDialog,
                                onPinShortcut = viewModel::pinShortcut,
                                onDeleteSlot = viewModel::deleteAccount,
                                onSetupWorkProfile = { navController.navigate(AppRoute.PROFILES) },
                                onOpenSecureFolder = {
                                    if (uiState.samsungInfo?.canOpenSecureFolderLauncher == true) {
                                        viewModel.openSamsungSecureFolder()
                                    } else {
                                        navController.navigate(AppRoute.SAMSUNG_GUIDE)
                                    }
                                },
                                onRefresh = viewModel::refreshAll
                            )
                        }

                        composable(AppRoute.NOTIFICATIONS_INBOX) {
                            NotificationsInboxScreen(
                                uiState = uiState,
                                onEnableNotificationAccess = viewModel::openNotificationAccessSettings,
                                onOpenBatterySettings = viewModel::openBatteryOptimizationSettings,
                                onOpenNotificationSettings = { navController.navigate(AppRoute.NOTIFICATION_SETTINGS) },
                                onRefreshStatus = viewModel::refreshNotificationAccessStatus,
                                onNotificationPermissionResult = viewModel::updateNotificationPermissionFlag,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onClearAll = viewModel::clearAllNotifications,
                                onNotificationClick = viewModel::markNotificationReadAndOpen,
                                onDeleteNotification = viewModel::deleteNotification
                            )
                        }

                        composable(AppRoute.PROFILES) {
                            WorkProfileScreen(
                                uiState = uiState,
                                buildProvisioningIntent = viewModel::buildProvisioningIntent,
                                onRefreshStatus = viewModel::refreshSystemInfo,
                                onOpenProfileStatus = viewModel::refreshSystemInfo,
                                onOpenSamsungGuide = { navController.navigate(AppRoute.SAMSUNG_GUIDE) },
                                onLaunchInWorkProfile = viewModel::launchAppInWorkProfile,
                                onRemoveManagedProfile = viewModel::removeManagedProfile,
                                onOpenAccountsSettings = viewModel::openWorkProfileSettings,
                                onShowMessage = viewModel::emitMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoute.SAMSUNG_GUIDE) {
                            SamsungGuideScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenSecureFolder = viewModel::openSamsungSecureFolder,
                                onOpenSecuritySettings = viewModel::openDeviceSettings
                            )
                        }

                        composable(AppRoute.NOTIFICATION_SETTINGS) {
                            NotificationSettingsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onPermissionResult = viewModel::updateNotificationPermissionFlag,
                                onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                                onOpenBatterySettings = viewModel::openBatteryOptimizationSettings,
                                onToggleCaptureAll = viewModel::setCaptureAllAppNotifications,
                                onToggleStorePreviews = viewModel::setStoreNotificationPreviews,
                                onToggleForwardWhenClosed = viewModel::setForwardAlertsWhenClosed,
                                onToggleSetupReminders = viewModel::setSetupRemindersEnabled,
                                onToggleCompatAlerts = viewModel::setCompatibilityAlertsEnabled,
                                onToggleQuietHours = viewModel::setQuietHoursEnabled,
                                onSelectQuietHoursRange = viewModel::setQuietHoursRange,
                                onSendTestNotification = viewModel::sendTestNotification,
                                onOpenSystemNotificationSettings = viewModel::openNotificationSettings
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAccountDialog) {
        val workReady = uiState.profileStatus?.isAppProfileOwner == true ||
            uiState.profileStatus?.crossProfileTargetAvailable == true
        val secureReady = uiState.samsungInfo?.canOpenSecureFolderLauncher == true
        AddCloneSlotDialog(
            installedApps = uiState.installedApps,
            existingSlot = editingAccount,
            workProfileReady = workReady,
            secureFolderReady = secureReady,
            onDismiss = viewModel::dismissAccountDialog,
            onSave = viewModel::saveSlot
        )
    }

    slotLaunchIssue?.let { issue ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = viewModel::dismissSlotLaunchIssue,
            title = { Text(issue.title) },
            text = { Text(issue.message) },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        viewModel.dismissSlotLaunchIssue()
                        if (issue.isWorkProfile) {
                            navController.navigate(AppRoute.PROFILES)
                        } else if (issue.isSecureFolder) {
                            viewModel.openDeviceSettings()
                        }
                    },
                    modifier = Modifier.testTag("slot_issue_primary_action")
                ) {
                    Text(
                        when {
                            issue.isWorkProfile -> "Setup Work Profile"
                            issue.isSecureFolder -> "Open Settings"
                            else -> "OK"
                        }
                    )
                }
            },
            dismissButton = {
                Row {
                    if (issue.canOpenMainCopy) {
                        androidx.compose.material3.TextButton(
                            onClick = {
                                viewModel.dismissSlotLaunchIssue()
                                viewModel.launchInstalledApp(
                                    issue.account.packageName,
                                    issue.account.appName
                                )
                            },
                            modifier = Modifier.testTag("slot_issue_open_main")
                        ) {
                            Text("Open Main App")
                        }
                    }
                    androidx.compose.material3.TextButton(
                        onClick = viewModel::dismissSlotLaunchIssue
                    ) {
                        Text("Close")
                    }
                }
            }
        )
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = ElectricBlue) {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
