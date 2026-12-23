package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppNotificationEntity
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NavyAccentCard
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

private enum class AlertFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    WORK("Work Profile")
}

@Composable
fun NotificationsInboxScreen(
    uiState: MainUiState,
    onEnableNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRefreshStatus: () -> Unit,
    onNotificationPermissionResult: (Boolean) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onNotificationClick: (AppNotificationEntity) -> Unit,
    onDeleteNotification: (Long) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(AlertFilter.ALL) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val postNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onNotificationPermissionResult(granted)
    }

    val iconMap = remember(uiState.installedApps) {
        uiState.installedApps.associateBy({ it.packageName }, { it.icon })
    }

    val filtered = remember(uiState.notifications, selectedFilter) {
        uiState.notifications.filter { item ->
            when (selectedFilter) {
                AlertFilter.ALL -> true
                AlertFilter.UNREAD -> !item.isRead
                AlertFilter.WORK -> item.isWorkProfile
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "All Notifications",
            subtitle = if (uiState.isNotificationListenerEnabled) {
                "Background active • Even when app is closed"
            } else {
                "Enable Notification Access to receive all alerts"
            },
            actions = {
                IconButton(
                    onClick = onRefreshStatus,
                    modifier = Modifier.testTag("alerts_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh status",
                        tint = Color.White
                    )
                }
                if (uiState.notifications.isNotEmpty()) {
                    IconButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("alerts_mark_all_read")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Mark all read",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("alerts_clear_all")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear notifications",
                            tint = Color.White
                        )
                    }
                }
                IconButton(
                    onClick = onOpenNotificationSettings,
                    modifier = Modifier.testTag("alerts_open_settings")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Notification Settings",
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Background Listener Status Card
            item {
                if (!uiState.isNotificationListenerEnabled) {
                    NavyAccentCard(contentPadding = 16.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricBlue.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = SkyAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Turn On Background Alerts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Allow Notification Access once so alerts arrive even when this app is closed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onEnableNotificationAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("enable_notification_access_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enable Notification Access")
                        }
                    }
                } else {
                    WhiteCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusPill(
                                text = "Background Active",
                                backgroundColor = StatusSuccessSoft,
                                contentColor = StatusSuccess,
                                icon = Icons.Rounded.CheckCircle
                            )
                            Text(
                                text = "${uiState.unreadNotificationsCount} unread",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("battery_unrestricted_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatterySaver,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Keep Alive")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Android delivers notifications from all apps to this local inbox even when closed. Tip: Set battery usage to Unrestricted on Samsung phones.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (!uiState.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("alerts_allow_shade_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Allow Shade Alerts When Closed")
                            }
                        }
                    }
                }
            }

            // Filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlertFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlueSoft,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = if (uiState.isNotificationListenerEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        title = if (uiState.isNotificationListenerEnabled) {
                            "Waiting for notifications"
                        } else {
                            "Notification Access is off"
                        },
                        body = if (uiState.isNotificationListenerEnabled) {
                            "New alerts from WhatsApp Business, Telegram, Gmail, and other apps will appear here automatically—even when Multi Business Cloner is closed."
                        } else {
                            "Tap Enable Notification Access above so Android can forward alerts from your apps into this private local inbox."
                        }
                    )
                }
            } else {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "notification_card" }
                ) { item ->
                    NotificationRowCard(
                        item = item,
                        icon = iconMap[item.packageName],
                        onClick = { onNotificationClick(item) },
                        onDismiss = { onDeleteNotification(item.id) }
                    )
                }
            }

            item {
                Surface(
                    color = StatusWarningSoft.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Privacy: All alerts stay 100% local on your phone. Samsung Secure Folder hides its notifications while locked unless unlocked inside One UI Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeep,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all saved notifications?") },
            text = {
                Text("This clears all ${uiState.notifications.size} notifications from this app's local inbox only. Notifications inside other apps are not affected.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    },
                    modifier = Modifier.testTag("confirm_clear_notifications")
                ) {
                    Text("Clear All", color = com.example.ui.theme.StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NotificationRowCard(
    item: AppNotificationEntity,
    icon: android.graphics.drawable.Drawable?,
    onClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val relativeTime = remember(item.timestamp) {
        DateUtils.getRelativeTimeSpanString(
            item.timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }

    WhiteCard(
        onClick = onClick,
        contentPadding = 12.dp,
        borderColor = if (!item.isRead) ElectricBlue.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppIconThumbnail(
                drawable = icon,
                appName = item.appName,
                packageName = item.packageName,
                size = 42.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.appName,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.isWorkProfile) {
                        StatusPill(
                            text = "Work",
                            backgroundColor = StatusInfoSoft,
                            contentColor = StatusInfo
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = relativeTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue)
                        )
                    }
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!item.isRead) FontWeight.Bold else FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.content.isNotBlank()) {
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("delete_notif_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = "Remove notification",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
