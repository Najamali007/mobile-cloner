package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.ui.components.NavyAccentCard
import com.example.ui.components.NavyHeader
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PrivacySecurityScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onToggleHideLabels: (Boolean) -> Unit,
    onToggleShowSystemApps: (Boolean) -> Unit,
    onToggleLockReminder: (Boolean) -> Unit,
    onBuildExportSummary: () -> String,
    onClearAllAccounts: () -> Unit,
    onClearAllNotifications: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showClearNotifsDialog by remember { mutableStateOf(false) }
    val prefs = uiState.preferences

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Privacy & Security",
            subtitle = "Zero-collection local architecture",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NavyAccentCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = SkyAccent
                        )
                        Text(
                            text = "Strict Local Privacy Guarantee",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val guarantees = listOf(
                        "Zero WhatsApp messages, chats, media, or contacts collected.",
                        "Zero passwords, 2FA tokens, or SMS OTP verification codes stored.",
                        "No cloud sync or external telemetry — Room & DataStore stay on-device.",
                        "Android backups disabled (allowBackup=false) for clean local isolation."
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        guarantees.forEach { line ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SkyAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Privacy Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    ToggleRow(
                        title = "Mask Account Labels on Dashboard",
                        subtitle = "Display generic IDs instead of business labels on the home summary.",
                        checked = prefs.hideSensitiveLabelsOnDashboard,
                        onCheckedChange = onToggleHideLabels,
                        testTag = "switch_hide_labels"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Screen-Lock Reminder",
                        subtitle = "Recommend setting a separate lock PIN inside Secure Folder or Work Profile.",
                        checked = prefs.lockScreenPrivacyReminder,
                        onCheckedChange = onToggleLockReminder,
                        testTag = "switch_lock_reminder"
                    )
                    HorizontalDivider(color = BorderHairline)
                    ToggleRow(
                        title = "Include System Apps in Scanner",
                        subtitle = "Show package-visible pre-installed apps alongside business apps.",
                        checked = prefs.showSystemAppsInList,
                        onCheckedChange = onToggleShowSystemApps,
                        testTag = "switch_show_system_apps"
                    )
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Minimal Permissions Audit",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AuditRow("POST_NOTIFICATIONS", "Optional runtime (Android 13+)")
                    HorizontalDivider(color = BorderHairline)
                    AuditRow("BIND_NOTIFICATION_LISTENER_SERVICE", "Optional user opt-in for all-app alerts")
                    HorizontalDivider(color = BorderHairline)
                    AuditRow("BIND_DEVICE_ADMIN", "Required only for Work Profile DPC")
                    HorizontalDivider(color = BorderHairline)
                    AuditRow("QUERY_ALL_PACKAGES", "NOT declared — uses <queries>")
                    HorizontalDivider(color = BorderHairline)
                    AuditRow("Contacts / SMS / Storage / Location", "NOT requested")
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Local Data Controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val summary = onBuildExportSummary()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Multi Business Cloner Metadata Summary")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            try {
                                context.startActivity(Intent.createChooser(sendIntent, "Export Metadata Summary"))
                            } catch (_: Exception) {
                                onShowMessage("No share target available on this device.")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_metadata_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Metadata Summary")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showClearDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_all_data_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Tracked Account Database")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showClearNotifsDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_all_notifs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Saved Notification History")
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all tracked accounts?") },
            text = {
                Text("This permanently deletes all ${uiState.accounts.size} local label entries from the Room database. Installed apps, Work Profiles, and messages are untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllAccounts()
                    },
                    modifier = Modifier.testTag("confirm_clear_all_data")
                ) {
                    Text("Clear All", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearNotifsDialog) {
        AlertDialog(
            onDismissRequest = { showClearNotifsDialog = false },
            title = { Text("Clear notification history?") },
            text = {
                Text("This permanently removes all ${uiState.notifications.size} locally saved notification records from this app.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearNotifsDialog = false
                        onClearAllNotifications()
                    },
                    modifier = Modifier.testTag("confirm_clear_all_notifs")
                ) {
                    Text("Clear All", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearNotifsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AuditRow(permission: String, status: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = permission,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            color = if (status.startsWith("NOT")) StatusSuccess else TextSecondary
        )
    }
}
