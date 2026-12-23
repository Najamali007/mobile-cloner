package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.NavyHeader
import com.example.ui.components.TransparencyNoticeBanner
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MoreToolsScreen(
    uiState: MainUiState,
    onOpenDashboard: () -> Unit,
    onOpenWorkProfile: () -> Unit,
    onOpenCompatibility: () -> Unit,
    onOpenSamsungGuide: () -> Unit,
    onOpenProfileStatus: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Tools & Setup",
            subtitle = "Work Profile, Samsung Secure Folder & settings"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WhiteCard(contentPadding = 4.dp) {
                    SettingsRowItem(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Android Work Profile Setup",
                        subtitle = uiState.profileStatus?.managedProfileStatusLabel ?: "One-time isolated space",
                        onClick = onOpenWorkProfile,
                        testTag = "settings_work_profile"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.FolderShared,
                        title = "Samsung Secure Folder Guide",
                        subtitle = if (uiState.samsungInfo?.isSecureFolderInstalled == true) {
                            "Secure Folder detected on this device"
                        } else {
                            "Step-by-step One UI setup instructions"
                        },
                        onClick = onOpenSamsungGuide,
                        testTag = "settings_samsung_guide"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.FactCheck,
                        title = "App Compatibility Checker",
                        subtitle = "Verify realistic WhatsApp Business & app slots",
                        onClick = onOpenCompatibility,
                        testTag = "settings_compatibility"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.Dashboard,
                        title = "Overview Dashboard",
                        subtitle = "${uiState.totalDetectedApps} apps • ${uiState.accounts.size} tracked accounts",
                        onClick = onOpenDashboard,
                        testTag = "settings_dashboard"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Profile Status Diagnostics",
                        subtitle = uiState.profileStatus?.androidVersionLabel ?: "Check Work Profile state",
                        onClick = onOpenProfileStatus,
                        testTag = "settings_profile_status"
                    )
                }
            }

            item {
                WhiteCard(contentPadding = 4.dp) {
                    SettingsRowItem(
                        icon = Icons.Rounded.Notifications,
                        title = "Notification Settings",
                        subtitle = if (uiState.preferences.setupRemindersEnabled) {
                            "Workspace reminders enabled"
                        } else {
                            "Manage optional reminders & quiet hours"
                        },
                        onClick = onOpenNotifications,
                        testTag = "settings_notifications"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.Storage,
                        title = "Storage Information",
                        subtitle = "Real device capacity & local DB size",
                        onClick = onOpenStorage,
                        testTag = "settings_storage"
                    )
                    HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsRowItem(
                        icon = Icons.Rounded.Security,
                        title = "Privacy & Security Settings",
                        subtitle = "Local-only storage, permission audit & data controls",
                        onClick = onOpenPrivacy,
                        testTag = "settings_privacy"
                    )
                }
            }

            item {
                TransparencyNoticeBanner(
                    title = "Multi Business Cloner v1.0",
                    text = "Built strictly with official Android Enterprise DPC APIs, PackageManager visibility declarations, Room local storage, and Samsung Knox guidance."
                )
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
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
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
