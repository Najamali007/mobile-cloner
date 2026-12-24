package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.NavyAccentCard
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TransparencyNoticeBanner
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WorkProfileScreen(
    uiState: MainUiState,
    buildProvisioningIntent: () -> Intent,
    onRefreshStatus: () -> Unit,
    onOpenProfileStatus: () -> Unit,
    onOpenSamsungGuide: () -> Unit,
    onLaunchInWorkProfile: (String) -> Unit,
    onRemoveManagedProfile: () -> Unit,
    onOpenAccountsSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var showConsentDialog by remember { mutableStateOf(false) }
    var showRemoveDialog by remember { mutableStateOf(false) }

    val provisioningLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onShowMessage("Android Work Profile provisioning started with your consent.")
        } else {
            onShowMessage("Work Profile setup was cancelled or declined by the system.")
        }
        onRefreshStatus()
    }

    val status = uiState.profileStatus

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Profiles & Work Profile",
            subtitle = "Android Enterprise DPC & Samsung Knox",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRefreshStatus,
                    modifier = Modifier.testTag("profiles_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.action_refresh),
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Current Work Profile Status Banner
            item {
                NavyAccentCard(contentPadding = 18.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElectricBlue.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = SkyAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status?.managedProfileStatusLabel ?: "Checking Android Enterprise…",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = status?.androidVersionLabel ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = SkyAccent.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = status?.statusDetailMessage
                            ?: "Inspecting DevicePolicyManager and UserManager profile ownership.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val ready = status?.workProfileProvisioningAllowed == true
                        StatusPill(
                            text = if (status?.isAppProfileOwner == true) {
                                "Profile Owner"
                            } else if (ready) {
                                "Provisioning Allowed"
                            } else {
                                "Restricted / Existing Profile"
                            },
                            backgroundColor = if (status?.isAppProfileOwner == true || ready) {
                                StatusSuccessSoft
                            } else {
                                StatusWarningSoft
                            },
                            contentColor = if (status?.isAppProfileOwner == true || ready) {
                                StatusSuccess
                            } else {
                                StatusWarning
                            },
                            icon = if (status?.isAppProfileOwner == true || ready) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.Info
                            }
                        )
                        StatusPill(
                            text = "${status?.activeUserProfileCount ?: 1} OS Profile(s)",
                            backgroundColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }
                }
            }

            // Work Profile Provisioning Actions Card
            item {
                WhiteCard {
                    Text(
                        text = "Android Work Profile Setup",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Creates an isolated Android Enterprise Work Profile managed locally by this app's BusinessDeviceAdminReceiver. Explicit Android system consent is always required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showConsentDialog = true },
                        enabled = status?.isAppProfileOwner != true,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_work_profile_setup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (status?.isAppProfileOwner == true) {
                                "Work Profile Already Active"
                            } else {
                                "Start Supported Work Profile Setup"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onRefreshStatus()
                                onShowMessage("Profile status refreshed.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_profile_status_button")
                        ) {
                            Text("Refresh Status")
                        }
                        OutlinedButton(
                            onClick = onOpenAccountsSettings,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_system_accounts_button")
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

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderHairline)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Open Apps Inside Work Profile",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Uses official Android CrossProfileApps / LauncherApps APIs. Apps must be installed inside the Work tab to open there.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onLaunchInWorkProfile("com.whatsapp.w4b") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("launch_wab_in_work_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open WhatsApp Business in Work Profile")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    if (status?.canRemoveManagedProfileDirectly == true) {
                        OutlinedButton(
                            onClick = { showRemoveDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("remove_work_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Remove Managed Work Profile")
                        }
                    } else {
                        Text(
                            text = "Note: Direct removal is enabled only when this app is the active Profile Owner. To delete another Work Profile, open Android Settings → Passwords & accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Samsung Secure Folder Bridge Card
            item {
                WhiteCard(
                    onClick = onOpenSamsungGuide,
                    modifier = Modifier.testTag("profiles_samsung_guide_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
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
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Samsung Secure Folder",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.samsungInfo?.isSamsungDevice == true) {
                                    "Manual Knox setup guide for your Galaxy device"
                                } else {
                                    "Samsung-only hardware isolation (view guide)"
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
            }

            // Limitations Card
            item {
                WhiteCard {
                    Text(
                        text = "Work Profile Limitations",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val limits = listOf(
                        "Android allows only one active managed Work Profile per user at a time (not unlimited profiles).",
                        "Requires explicit user consent through Android's system provisioning wizard.",
                        "Some consumer or banking devices restrict unmanaged DPC enrollment after initial setup.",
                        "Apps inside the Work Profile maintain separate storage, contacts, and notifications from your personal side."
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        limits.forEach { limit ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = StatusWarning,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = limit,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                TransparencyNoticeBanner(
                    title = "Consent-First Enterprise Architecture",
                    text = "This app never silently enrolls device admin policies. Provisioning opens the official Android OS wizard with BusinessDeviceAdminReceiver."
                )
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Start Android Work Profile Setup?") },
            text = {
                Text(
                    "Android will launch its official managed profile wizard with Multi Business Cloner as the local DPC controller. You must review and approve Android's terms before any Work Profile is created. This does not touch your personal WhatsApp data."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConsentDialog = false
                        try {
                            provisioningLauncher.launch(buildProvisioningIntent())
                        } catch (e: Exception) {
                            onShowMessage(
                                "This device could not launch managed profile provisioning: ${e.localizedMessage ?: "Unsupported action"}"
                            )
                        }
                    },
                    modifier = Modifier.testTag("confirm_work_profile_consent")
                ) {
                    Text("Continue to Android Setup", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text("Remove Managed Work Profile?") },
            text = {
                Text(
                    "This invokes DevicePolicyManager.wipeData(0) to permanently delete the Work Profile and all apps/data inside it. Personal apps and chats outside the Work Profile are NOT affected."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                        onRemoveManagedProfile()
                    },
                    modifier = Modifier.testTag("confirm_remove_work_profile")
                ) {
                    Text("Delete Work Profile", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
