package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.IsolationMethod
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TransparencyNoticeBanner
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onAddAccount: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenWorkProfile: () -> Unit,
    onOpenSamsungGuide: () -> Unit,
    onOpenCompatibility: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenProfileStatus: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Premium Dark Navy Hero Banner with Generated Artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyDeep)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_workspace),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.96f),
                                    NavyDeep.copy(alpha = 0.80f),
                                    NavyPrimary.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(
                            text = if (uiState.samsungInfo?.isSamsungDevice == true) {
                                "Galaxy Ready"
                            } else {
                                "Android Enterprise"
                            },
                            backgroundColor = ElectricBlue.copy(alpha = 0.25f),
                            contentColor = SkyAccent,
                            icon = Icons.Rounded.VerifiedUser
                        )
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("dashboard_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = Color.White
                            )
                        }
                    }

                    Text(
                        text = "Multi Business\nCloner",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Organize independent WhatsApp Business & work accounts using official Android Work Profile and Samsung Secure Folder isolation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.widthIn(max = 320.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = onAddAccount,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_add_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_add_account))
                        }
                        Surface(
                            onClick = onOpenWorkProfile,
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_work_profile_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Profile Setup",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Main Body Container with Centered Max Width on Tablets
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // KPI Metric Grid (2x2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardMetricCard(
                        title = "Detected Apps",
                        value = if (uiState.isLoadingApps) "…" else uiState.totalDetectedApps.toString(),
                        subtitle = "Package-visible",
                        icon = Icons.Rounded.Apps,
                        iconTint = ElectricBlue,
                        iconBg = ElectricBlueSoft,
                        onClick = onOpenApps,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_detected_apps")
                    )
                    DashboardMetricCard(
                        title = "Supported Apps",
                        value = if (uiState.isLoadingApps) "…" else uiState.supportedAppsCount.toString(),
                        subtitle = "Business rules",
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = StatusSuccess,
                        iconBg = StatusSuccessSoft,
                        onClick = onOpenCompatibility,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_supported_apps")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val profile = uiState.profileStatus
                    val wpValue = when {
                        profile?.isAppProfileOwner == true -> "Active"
                        profile?.isRunningInsideManagedProfile == true -> "Managed"
                        profile?.workProfileProvisioningAllowed == true -> "Ready"
                        else -> "Check"
                    }
                    val wpColor = when {
                        profile?.isAppProfileOwner == true || profile?.isRunningInsideManagedProfile == true -> StatusSuccess
                        profile?.workProfileProvisioningAllowed == true -> StatusInfo
                        else -> StatusWarning
                    }
                    val wpBg = when {
                        profile?.isAppProfileOwner == true || profile?.isRunningInsideManagedProfile == true -> StatusSuccessSoft
                        profile?.workProfileProvisioningAllowed == true -> StatusInfoSoft
                        else -> StatusWarningSoft
                    }

                    DashboardMetricCard(
                        title = "Work Profile",
                        value = wpValue,
                        subtitle = profile?.activeUserProfileCount?.let { "$it OS profile(s)" } ?: "Inspecting…",
                        icon = Icons.Rounded.AdminPanelSettings,
                        iconTint = wpColor,
                        iconBg = wpBg,
                        onClick = onOpenProfileStatus,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_work_profile")
                    )
                    DashboardMetricCard(
                        title = "Tracked Accounts",
                        value = uiState.accounts.size.toString(),
                        subtitle = "Local Room DB",
                        icon = Icons.Rounded.BusinessCenter,
                        iconTint = NavyPrimary,
                        iconBg = Color(0xFFE2E8F0),
                        onClick = onOpenAccounts,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_tracked_accounts")
                    )
                }

                // Samsung Secure Folder Feature Card
                WhiteCard(
                    onClick = onOpenSamsungGuide,
                    modifier = Modifier.testTag("dashboard_secure_folder_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(NavyDeep, ElectricBlue))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderShared,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Samsung Secure Folder Guide",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.samsungInfo?.isSecureFolderInstalled == true) {
                                    "Secure Folder detected — step-by-step Knox setup"
                                } else {
                                    "Official One UI setup steps & isolation limits"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = ElectricBlue
                        )
                    }
                }

                // Quick Actions Row
                SectionHeader(title = "Quick Tools")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickToolTile(
                        title = "Compatibility",
                        subtitle = "Check packages",
                        icon = Icons.Rounded.FactCheck,
                        onClick = onOpenCompatibility,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tool_compatibility")
                    )
                    QuickToolTile(
                        title = "Storage",
                        subtitle = "Device & app",
                        icon = Icons.Rounded.Storage,
                        onClick = onOpenStorage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tool_storage")
                    )
                }

                // Recent Tracked Business Accounts
                SectionHeader(
                    title = "Business Accounts",
                    actionText = "Manage all",
                    onActionClick = onOpenAccounts
                )
                AnimatedVisibility(visible = true, enter = fadeIn()) {
                    if (uiState.accounts.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.BusinessCenter,
                            title = stringResource(R.string.empty_accounts_title),
                            body = stringResource(R.string.empty_accounts_body),
                            action = {
                                Button(
                                    onClick = onAddAccount,
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    modifier = Modifier.testTag("empty_add_account_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Track First Account")
                                }
                            }
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.accounts.take(3).forEach { account ->
                                val methodLabel = IsolationMethod.entries
                                    .firstOrNull { it.name == account.isolationMethod }
                                    ?.shortLabel ?: account.isolationMethod
                                WhiteCard(
                                    onClick = onOpenAccounts,
                                    contentPadding = 14.dp
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(ElectricBlueSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = ElectricBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (uiState.preferences.hideSensitiveLabelsOnDashboard) {
                                                    "Business Account #${account.id}"
                                                } else {
                                                    account.label
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${account.appName} • $methodLabel",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        StatusPill(
                                            text = account.status.lowercase()
                                                .replaceFirstChar { it.uppercase() }
                                                .replace("_", " "),
                                            backgroundColor = StatusInfoSoft,
                                            contentColor = StatusInfo
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.isLoadingApps) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ElectricBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scanning package-visible applications…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                TransparencyNoticeBanner(
                    text = stringResource(R.string.honest_notice_short)
                )
            }
        }
    }
}

@Composable
private fun DashboardMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WhiteCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WhiteCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElectricBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
