package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationSettingsScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onToggleCaptureAll: (Boolean) -> Unit,
    onToggleStorePreviews: (Boolean) -> Unit,
    onToggleForwardWhenClosed: (Boolean) -> Unit,
    onToggleSetupReminders: (Boolean) -> Unit,
    onToggleCompatAlerts: (Boolean) -> Unit,
    onToggleQuietHours: (Boolean) -> Unit,
    onSelectQuietHoursRange: (String) -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenSystemNotificationSettings: () -> Unit
) {
    val prefs = uiState.preferences
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionResult(granted)
        if (granted) {
            onToggleSetupReminders(true)
        }
    }

    val quietOptions = listOf("22:00 – 07:00", "21:00 – 08:00", "20:00 – 07:30", "18:00 – 09:00")

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Notification Settings",
            subtitle = "Background all-app alerts & quiet hours",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WhiteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Background App Listener",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Delivers notifications from all apps even when this app is closed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(
                            text = if (uiState.isNotificationListenerEnabled) "Active" else "Off",
                            backgroundColor = if (uiState.isNotificationListenerEnabled) StatusSuccessSoft else StatusWarningSoft,
                            contentColor = if (uiState.isNotificationListenerEnabled) StatusSuccess else StatusWarning,
                            icon = if (uiState.isNotificationListenerEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsOff
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenNotificationAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_open_notif_access")
                        ) {
                            Text(
                                if (uiState.isNotificationListenerEnabled) "Manage Access" else "Enable Access"
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenBatterySettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_open_battery")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatterySaver,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keep Alive")
                        }
                    }
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "All-App Background Capture",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    ToggleRow(
                        title = "Capture All App Notifications",
                        subtitle = "Log alerts from WhatsApp Business, Telegram, Gmail, and other apps locally.",
                        checked = prefs.captureAllAppNotifications,
                        onCheckedChange = onToggleCaptureAll,
                        testTag = "switch_capture_all"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Alert Even When App Is Closed",
                        subtitle = "Post high-priority unified alerts in your notification shade from the background service.",
                        checked = prefs.forwardAlertsWhenClosed,
                        onCheckedChange = onToggleForwardWhenClosed,
                        testTag = "switch_forward_closed"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Show Message Previews",
                        subtitle = "Disable to store only app name and title for extra privacy.",
                        checked = prefs.storeNotificationPreviews,
                        onCheckedChange = onToggleStorePreviews,
                        testTag = "switch_store_previews"
                    )
                }
            }

            item {
                WhiteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Post Notification Permission",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Required on Android 13+ to display unified alerts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusPill(
                            text = if (uiState.hasNotificationPermission) "Granted" else "Off",
                            backgroundColor = if (uiState.hasNotificationPermission) StatusSuccessSoft else StatusWarningSoft,
                            contentColor = if (uiState.hasNotificationPermission) StatusSuccess else StatusWarning,
                            icon = if (uiState.hasNotificationPermission) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsOff
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!uiState.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("request_notif_permission_button")
                            ) {
                                Text("Allow Alerts")
                            }
                        } else {
                            Button(
                                onClick = onSendTestNotification,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("send_test_notif_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Test Alert")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenSystemNotificationSettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_sys_notif_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("OS Settings")
                        }
                    }
                }
            }

            item {
                WhiteCard {
                    ToggleRow(
                        title = "Workspace Setup Reminders",
                        subtitle = "Optional reminders when an account is still in Planned or Needs Setup status.",
                        checked = prefs.setupRemindersEnabled,
                        onCheckedChange = { enable ->
                            if (enable && !uiState.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleSetupReminders(enable)
                            }
                        },
                        testTag = "switch_setup_reminders"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Compatibility Notices",
                        subtitle = "Highlight isolation rule notes when reviewing installed business apps.",
                        checked = prefs.compatibilityAlertsEnabled,
                        onCheckedChange = onToggleCompatAlerts,
                        testTag = "switch_compat_alerts"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Business Quiet Hours",
                        subtitle = "Pause forwarded background alerts overnight.",
                        checked = prefs.quietHoursEnabled,
                        onCheckedChange = onToggleQuietHours,
                        testTag = "switch_quiet_hours"
                    )

                    if (prefs.quietHoursEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            quietOptions.forEach { range ->
                                FilterChip(
                                    selected = prefs.quietHoursRange == range,
                                    onClick = { onSelectQuietHoursRange(range) },
                                    label = { Text(range) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlueSoft,
                                        selectedLabelColor = NavyDeep
                                    )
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
internal fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
