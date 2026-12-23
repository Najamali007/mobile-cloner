package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusNeutral
import com.example.ui.theme.StatusNeutralSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileStatusScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenAccountsSettings: () -> Unit
) {
    val profile = uiState.profileStatus
    val samsung = uiState.samsungInfo

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Profile Status",
            subtitle = "Live Android Enterprise & Knox diagnostics",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("profile_status_refresh")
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
            item {
                WhiteCard {
                    Text(
                        text = "Android Enterprise Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DiagnosticRow(
                        label = "Overall State",
                        value = profile?.managedProfileStatusLabel ?: "Checking…",
                        tone = if (profile?.isAppProfileOwner == true) Tone.SUCCESS else Tone.INFO
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Provisioning Allowed",
                        value = boolLabel(profile?.workProfileProvisioningAllowed),
                        tone = if (profile?.workProfileProvisioningAllowed == true) Tone.SUCCESS else Tone.WARNING
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "App Is Profile Owner",
                        value = boolLabel(profile?.isAppProfileOwner),
                        tone = if (profile?.isAppProfileOwner == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Running in Managed Profile",
                        value = boolLabel(profile?.isRunningInsideManagedProfile),
                        tone = if (profile?.isRunningInsideManagedProfile == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Active OS User Profiles",
                        value = (profile?.activeUserProfileCount ?: 1).toString(),
                        tone = Tone.INFO
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Cross-Profile Launch Ready",
                        value = boolLabel(profile?.crossProfileTargetAvailable),
                        tone = if (profile?.crossProfileTargetAvailable == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Work Apps Exposed",
                        value = (profile?.crossProfileAppCount ?: 0).toString(),
                        tone = Tone.NEUTRAL
                    )
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Device & API Compatibility",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DiagnosticRow(
                        label = "Android Version",
                        value = profile?.androidVersionLabel ?: "—",
                        tone = Tone.INFO
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "DPC API 31+ Compliance Mode",
                        value = if (profile?.supportsDpcApi31Plus == true) "Active" else "Legacy",
                        tone = Tone.SUCCESS
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Security Patch",
                        value = profile?.securityPatchLevel ?: "—",
                        tone = Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Manufacturer / Model",
                        value = samsung?.let { "${it.manufacturer} ${it.model}" } ?: "—",
                        tone = Tone.NEUTRAL
                    )
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Samsung Knox Detection",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DiagnosticRow(
                        label = "Samsung Galaxy Hardware",
                        value = boolLabel(samsung?.isSamsungDevice),
                        tone = if (samsung?.isSamsungDevice == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Secure Folder Visible",
                        value = boolLabel(samsung?.isSecureFolderInstalled),
                        tone = if (samsung?.isSecureFolderInstalled == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Dual Messenger Agent",
                        value = boolLabel(samsung?.isDualMessengerInstalled),
                        tone = if (samsung?.isDualMessengerInstalled == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    HorizontalDivider(color = BorderHairline)
                    DiagnosticRow(
                        label = "Knox Container Core",
                        value = boolLabel(samsung?.isKnoxContainerCorePresent),
                        tone = if (samsung?.isKnoxContainerCorePresent == true) Tone.SUCCESS else Tone.NEUTRAL
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenAccountsSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Open Android Accounts & Profiles Settings")
                    }
                }
            }
        }
    }
}

private enum class Tone { SUCCESS, INFO, WARNING, NEUTRAL }

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    tone: Tone
) {
    val (bg, fg) = when (tone) {
        Tone.SUCCESS -> StatusSuccessSoft to StatusSuccess
        Tone.INFO -> StatusInfoSoft to StatusInfo
        Tone.WARNING -> StatusWarningSoft to StatusWarning
        Tone.NEUTRAL -> StatusNeutralSoft to StatusNeutral
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        StatusPill(
            text = value,
            backgroundColor = bg,
            contentColor = fg
        )
    }
}

private fun boolLabel(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "…"
}
