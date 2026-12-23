package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BusinessAccountEntity
import com.example.domain.model.AccountStatus
import com.example.domain.model.IsolationMethod
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NavyAccentCard
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.StatusNeutral
import com.example.ui.theme.StatusNeutralSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun AccountManagerScreen(
    uiState: MainUiState,
    onAddAccount: () -> Unit,
    onEditAccount: (BusinessAccountEntity) -> Unit,
    onDeleteAccount: (BusinessAccountEntity) -> Unit,
    onLaunchApp: (pkg: String, appName: String) -> Unit,
    onLaunchInWorkProfile: (pkg: String) -> Unit,
    onOpenSecureFolder: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<BusinessAccountEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            NavyHeader(
                title = "Clone & Account Manager",
                subtitle = "${uiState.accounts.size} locally tracked • Metadata only",
                actions = {
                    IconButton(
                        onClick = onAddAccount,
                        modifier = Modifier.testTag("accounts_header_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.action_add_account),
                            tint = Color.White
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NavyAccentCard(contentPadding = 16.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Workspaces,
                                contentDescription = null,
                                tint = SkyAccent
                            )
                            Text(
                                text = "Realistic WhatsApp Business Slots",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "On a supported Samsung Galaxy, OS-backed isolation normally provides up to 3 independent WhatsApp Business registrations: 1 Personal Profile, 1 Android Work Profile, and 1 Samsung Secure Folder. Each requires its own phone number.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }
                }

                if (uiState.accounts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.BusinessCenter,
                            title = stringResource(R.string.empty_accounts_title),
                            body = stringResource(R.string.empty_accounts_body),
                            action = {
                                Button(
                                    onClick = onAddAccount,
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    modifier = Modifier.testTag("accounts_empty_add_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Business Account")
                                }
                            }
                        )
                    }
                } else {
                    items(
                        items = uiState.accounts,
                        key = { it.id }
                    ) { account ->
                        AccountRecordCard(
                            account = account,
                            onEdit = { onEditAccount(account) },
                            onDelete = { pendingDelete = account },
                            onOpenPersonal = { onLaunchApp(account.packageName, account.appName) },
                            onOpenWork = { onLaunchInWorkProfile(account.packageName) },
                            onOpenSecureFolder = onOpenSecureFolder
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddAccount,
            containerColor = ElectricBlue,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("accounts_fab_add")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.action_add_account)
            )
        }
    }

    pendingDelete?.let { account ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove tracked account?") },
            text = {
                Text(
                    "This removes only the local label \"${account.label}\" from Multi Business Cloner. It does not uninstall ${account.appName} or delete any messages."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAccount(account)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Remove", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountRecordCard(
    account: BusinessAccountEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenPersonal: () -> Unit,
    onOpenWork: () -> Unit,
    onOpenSecureFolder: () -> Unit
) {
    val method = IsolationMethod.entries.firstOrNull { it.name == account.isolationMethod }
    val status = AccountStatus.entries.firstOrNull { it.name == account.status } ?: AccountStatus.PLANNED
    val (statusBg, statusFg) = when (status) {
        AccountStatus.ACTIVE -> StatusSuccessSoft to StatusSuccess
        AccountStatus.PLANNED -> StatusInfoSoft to StatusInfo
        AccountStatus.NEEDS_SETUP -> StatusWarningSoft to StatusWarning
        AccountStatus.PAUSED -> StatusNeutralSoft to StatusNeutral
    }

    WhiteCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ElectricBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = account.appName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = account.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = status.label,
                backgroundColor = statusBg,
                contentColor = statusFg
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusPill(
                text = method?.label ?: account.isolationMethod,
                backgroundColor = ElectricBlueSoft.copy(alpha = 0.7f),
                contentColor = NavyDeep
            )
            if (account.businessRole.isNotBlank()) {
                StatusPill(
                    text = account.businessRole,
                    backgroundColor = StatusNeutralSoft,
                    contentColor = TextSecondary
                )
            }
        }

        if (account.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = account.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                val (actionLabel, actionClick) = when (method) {
                    IsolationMethod.WORK_PROFILE -> "Open in Work" to onOpenWork
                    IsolationMethod.SAMSUNG_SECURE_FOLDER -> "Open Secure Folder" to onOpenSecureFolder
                    else -> "Open App" to onOpenPersonal
                }
                TextButton(onClick = actionClick) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(actionLabel)
                }
            }
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_account_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${account.label}",
                        tint = NavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_account_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Remove ${account.label}",
                        tint = StatusError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
