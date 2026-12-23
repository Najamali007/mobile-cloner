package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.notifications.NotificationHelper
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
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.setValue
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
import com.example.domain.model.AppRoute
import com.example.domain.model.InstalledAppInfo
import com.example.ui.components.AccountEditorDialog
import com.example.ui.components.AppIsolationSheet
import com.example.ui.screens.AccountManagerScreen
import com.example.ui.screens.CompatibilityCheckerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MoreToolsScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.NotificationsInboxScreen
import com.example.ui.screens.PrivacySecurityScreen
import com.example.ui.screens.ProfileStatusScreen
import com.example.ui.screens.QuickSelectAppsScreen
import com.example.ui.screens.SamsungGuideScreen
import com.example.ui.screens.StorageInfoScreen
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )
        pendingRouteState.value = intent?.getStringExtra("open_route")
        setContent {
            MultiBusinessClonerTheme {
                MultiBusinessClonerApp(
                    openRouteOnLaunch = pendingRouteState.value,
                    onRouteConsumed = { pendingRouteState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra("open_route")?.let { route ->
            pendingRouteState.value = route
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
        route = AppRoute.INSTALLED_APPS,
        label = "Apps",
        selectedIcon = Icons.Rounded.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_apps"
    ),
    NavDestination(
        route = AppRoute.ACCOUNTS,
        label = "Accounts",
        selectedIcon = Icons.Rounded.BusinessCenter,
        unselectedIcon = Icons.Outlined.BusinessCenter,
        testTag = "nav_accounts"
    ),
    NavDestination(
        route = AppRoute.NOTIFICATIONS_INBOX,
        label = "Alerts",
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        testTag = "nav_alerts"
    ),
    NavDestination(
        route = AppRoute.SETTINGS,
        label = "Tools",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_settings"
    )
)

@Composable
fun MultiBusinessClonerApp(
    openRouteOnLaunch: String? = null,
    onRouteConsumed: () -> Unit = {},
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showAccountDialog by viewModel.showAddAccountDialog.collectAsStateWithLifecycle()
    val editingAccount by viewModel.editingAccount.collectAsStateWithLifecycle()
    val prefillPackage by viewModel.prefillPackage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedAppForSheet by remember { mutableStateOf<InstalledAppInfo?>(null) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.INSTALLED_APPS
    val showTopLevelNav = topLevelDestinations.any { it.route == currentRoute }

    // Refresh Notification Access & permissions instantly whenever returning from Android Settings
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
                        startDestination = AppRoute.INSTALLED_APPS,
                        enterTransition = { fadeIn(tween(120)) },
                        exitTransition = { fadeOut(tween(90)) },
                        popEnterTransition = { EnterTransition.None },
                        popExitTransition = { ExitTransition.None }
                    ) {
                        composable(AppRoute.INSTALLED_APPS) {
                            QuickSelectAppsScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateAppSearch,
                                onFilterChange = viewModel::updateAppFilter,
                                onRefresh = { viewModel.refreshInstalledApps() },
                                onSelectApp = { app -> selectedAppForSheet = app },
                                onOpenWorkProfile = { navController.navigate(AppRoute.PROFILES) }
                            )
                        }

                        composable(AppRoute.ACCOUNTS) {
                            AccountManagerScreen(
                                uiState = uiState,
                                onAddAccount = { viewModel.openAddAccountDialog() },
                                onEditAccount = viewModel::openEditAccountDialog,
                                onDeleteAccount = viewModel::deleteAccount,
                                onLaunchApp = viewModel::launchInstalledApp,
                                onLaunchInWorkProfile = viewModel::launchAppInWorkProfile,
                                onOpenSecureFolder = {
                                    if (uiState.samsungInfo?.canOpenSecureFolderLauncher == true) {
                                        viewModel.openSamsungSecureFolder()
                                    } else {
                                        navController.navigate(AppRoute.SAMSUNG_GUIDE)
                                    }
                                }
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

                        composable(AppRoute.SETTINGS) {
                            MoreToolsScreen(
                                uiState = uiState,
                                onOpenDashboard = { navController.navigate(AppRoute.DASHBOARD) },
                                onOpenWorkProfile = { navController.navigate(AppRoute.PROFILES) },
                                onOpenCompatibility = { navController.navigate(AppRoute.COMPATIBILITY_CHECKER) },
                                onOpenSamsungGuide = { navController.navigate(AppRoute.SAMSUNG_GUIDE) },
                                onOpenProfileStatus = {
                                    viewModel.refreshSystemInfo()
                                    navController.navigate(AppRoute.PROFILE_STATUS)
                                },
                                onOpenNotifications = { navController.navigate(AppRoute.NOTIFICATION_SETTINGS) },
                                onOpenStorage = {
                                    viewModel.refreshStorage()
                                    navController.navigate(AppRoute.STORAGE_INFO)
                                },
                                onOpenPrivacy = { navController.navigate(AppRoute.PRIVACY_SECURITY) }
                            )
                        }

                        composable(AppRoute.DASHBOARD) {
                            DashboardScreen(
                                uiState = uiState,
                                onRefresh = viewModel::refreshAll,
                                onAddAccount = { viewModel.openAddAccountDialog() },
                                onOpenApps = { navController.navigateTopLevel(AppRoute.INSTALLED_APPS) },
                                onOpenAccounts = { navController.navigateTopLevel(AppRoute.ACCOUNTS) },
                                onOpenWorkProfile = { navController.navigate(AppRoute.PROFILES) },
                                onOpenSamsungGuide = { navController.navigate(AppRoute.SAMSUNG_GUIDE) },
                                onOpenCompatibility = { navController.navigate(AppRoute.COMPATIBILITY_CHECKER) },
                                onOpenStorage = {
                                    viewModel.refreshStorage()
                                    navController.navigate(AppRoute.STORAGE_INFO)
                                },
                                onOpenProfileStatus = {
                                    viewModel.refreshSystemInfo()
                                    navController.navigate(AppRoute.PROFILE_STATUS)
                                }
                            )
                        }

                        composable(AppRoute.PROFILES) {
                            WorkProfileScreen(
                                uiState = uiState,
                                buildProvisioningIntent = viewModel::buildProvisioningIntent,
                                onRefreshStatus = viewModel::refreshSystemInfo,
                                onOpenProfileStatus = { navController.navigate(AppRoute.PROFILE_STATUS) },
                                onOpenSamsungGuide = { navController.navigate(AppRoute.SAMSUNG_GUIDE) },
                                onLaunchInWorkProfile = viewModel::launchAppInWorkProfile,
                                onRemoveManagedProfile = viewModel::removeManagedProfile,
                                onOpenAccountsSettings = viewModel::openWorkProfileSettings,
                                onShowMessage = viewModel::emitMessage
                            )
                        }

                        composable(AppRoute.COMPATIBILITY_CHECKER) {
                            CompatibilityCheckerScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onQueryChange = viewModel::updateCheckerQuery,
                                onCheckPackage = viewModel::checkCompatibility,
                                onTrackFromReport = { name, pkg ->
                                    viewModel.openAddAccountDialog(name, pkg)
                                }
                            )
                        }

                        composable(AppRoute.SAMSUNG_GUIDE) {
                            SamsungGuideScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenSecureFolder = viewModel::openSamsungSecureFolder,
                                onOpenSecuritySettings = viewModel::openSecuritySettings
                            )
                        }

                        composable(AppRoute.PROFILE_STATUS) {
                            ProfileStatusScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onRefresh = viewModel::refreshSystemInfo,
                                onOpenAccountsSettings = viewModel::openWorkProfileSettings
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

                        composable(AppRoute.STORAGE_INFO) {
                            StorageInfoScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onRefresh = viewModel::refreshStorage,
                                onClearCache = viewModel::clearLocalCache
                            )
                        }

                        composable(AppRoute.PRIVACY_SECURITY) {
                            PrivacySecurityScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleHideLabels = viewModel::setHideSensitiveLabels,
                                onToggleShowSystemApps = viewModel::setShowSystemApps,
                                onToggleLockReminder = viewModel::setLockScreenPrivacyReminder,
                                onBuildExportSummary = viewModel::buildMetadataSummaryText,
                                onClearAllAccounts = viewModel::clearAllAccounts,
                                onClearAllNotifications = viewModel::clearAllNotifications,
                                onShowMessage = viewModel::emitMessage
                            )
                        }
                    }
                }
            }
        }
    }

    selectedAppForSheet?.let { app ->
        AppIsolationSheet(
            app = app,
            profileStatus = uiState.profileStatus,
            samsungInfo = uiState.samsungInfo,
            onDismiss = { selectedAppForSheet = null },
            onOpenInWorkProfile = { viewModel.launchAppInWorkProfile(app.packageName) },
            onStartWorkProfileSetup = { navController.navigate(AppRoute.PROFILES) },
            onOpenSecureFolder = {
                if (uiState.samsungInfo?.canOpenSecureFolderLauncher == true) {
                    viewModel.openSamsungSecureFolder()
                } else {
                    navController.navigate(AppRoute.SAMSUNG_GUIDE)
                }
            },
            onTrackAccount = { viewModel.openAddAccountDialog(app.appName, app.packageName) },
            onOpenPersonal = { viewModel.launchInstalledApp(app.packageName, app.appName) }
        )
    }

    if (showAccountDialog) {
        AccountEditorDialog(
            existing = editingAccount,
            prefill = prefillPackage,
            onDismiss = viewModel::dismissAccountDialog,
            onSave = viewModel::saveAccount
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
