package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessAccountEntity
import com.example.domain.model.IsolationMethod
import com.example.domain.model.SlotBadgeColor
import com.example.domain.model.SlotBadgeIcon
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.EmptyStateCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoSoft
import com.example.ui.theme.StatusNeutral
import com.example.ui.theme.StatusNeutralSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SimpleClonesHomeScreen(
    uiState: MainUiState,
    onAddSlot: () -> Unit,
    onOpenSlot: (BusinessAccountEntity) -> Unit,
    onEditSlot: (BusinessAccountEntity) -> Unit,
    onPinShortcut: (BusinessAccountEntity) -> Unit,
    onDeleteSlot: (BusinessAccountEntity) -> Unit,
    onSetupWorkProfile: () -> Unit,
    onOpenSecureFolder: () -> Unit,
    onRefresh: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<BusinessAccountEntity?>(null) }

    val iconMap = remember(uiState.installedApps) {
        uiState.installedApps.associateBy({ it.packageName }, { it.icon })
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Simple, crisp Dark Navy header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyDeep, NavyPrimary)))
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Clones",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${uiState.accounts.size} saved • Tap to open or + Add",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkyAccent.copy(alpha = 0.92f)
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("clones_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh apps",
                            tint = Color.White
                        )
                    }
                }
            }

            // Ultra-minimal quick strip for the only 2 real OS spaces (no clutter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSpacePill(
                    label = if (uiState.profileStatus?.isAppProfileOwner == true) {
                        "Work Ready"
                    } else {
                        "Work Profile"
                    },
                    active = uiState.profileStatus?.isAppProfileOwner == true ||
                        uiState.profileStatus?.crossProfileTargetAvailable == true,
                    onClick = onSetupWorkProfile,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pill_work_profile")
                )
                QuickSpacePill(
                    label = "Secure Folder",
                    active = uiState.samsungInfo?.isSecureFolderInstalled == true,
                    onClick = onOpenSecureFolder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pill_secure_folder")
                )
            }

            if (uiState.accounts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Widgets,
                        title = "No apps added yet",
                        body = "Tap + Add to pick any app, give it a custom 5-character name and badge icon, and pin it to your home screen.",
                        action = {
                            Button(
                                onClick = onAddSlot,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_add_clone_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add App")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(64.dp))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.accounts,
                        key = { it.id },
                        contentType = { "slot_tile" }
                    ) { account ->
                        CloneSlotTile(
                            account = account,
                            appIcon = iconMap[account.packageName],
                            onOpen = { onOpenSlot(account) },
                            onEdit = { onEditSlot(account) },
                            onPinShortcut = { onPinShortcut(account) },
                            onDelete = { pendingDelete = account }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddSlot,
            containerColor = ElectricBlue,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("clones_fab_add")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add app slot"
            )
        }
    }

    pendingDelete?.let { account ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete \"${account.label}\"?") },
            text = {
                Text("Removes this slot and its local folder metadata only. Your original ${account.appName} stays untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSlot(account)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_slot")
                ) {
                    Text("Delete", color = StatusError)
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

@Composable
private fun QuickSpacePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (active) StatusSuccessSoft else Color.White,
        border = BorderStroke(1.dp, if (active) StatusSuccess.copy(alpha = 0.35f) else BorderHairline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (active) StatusSuccess else StatusNeutral)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) StatusSuccess else NavyDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CloneSlotTile(
    account: BusinessAccountEntity,
    appIcon: Drawable?,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onPinShortcut: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val badgeIcon = SlotBadgeIcon.fromName(account.badgeIcon)
    val badgeColor = SlotBadgeColor.fromName(account.badgeColor)
    val method = IsolationMethod.entries.firstOrNull { it.name == account.isolationMethod }

    val (spaceLabel, spaceBg, spaceFg) = when (method) {
        IsolationMethod.WORK_PROFILE -> Triple("Work", StatusInfoSoft, StatusInfo)
        IsolationMethod.SAMSUNG_SECURE_FOLDER -> Triple("Secure", ElectricBlueSoft, NavyDeep)
        else -> Triple("Main", StatusNeutralSoft, TextSecondary)
    }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slot_tile_${account.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Corner Menu (minimum 48.dp touch target)
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("slot_menu_${account.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Slot options",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Add to Home Screen") },
                        leadingIcon = { Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onPinShortcut()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Name & Icon") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = StatusError) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = StatusError) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // App icon with custom colored badge icon overlay
                Box(modifier = Modifier.size(66.dp)) {
                    AppIconThumbnail(
                        drawable = appIcon,
                        appName = account.appName,
                        packageName = account.packageName,
                        size = 58.dp
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(badgeColor.color)
                            .border(2.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = badgeIcon.icon,
                            contentDescription = badgeIcon.label,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Custom 5-character label
                Text(
                    text = account.label.ifBlank { account.appName.take(5) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = account.appName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = spaceBg,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = spaceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = spaceFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
