package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.InstalledAppInfo
import com.example.domain.model.ProfileStatusInfo
import com.example.domain.model.SamsungEnvironmentInfo
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppIsolationSheet(
    app: InstalledAppInfo,
    profileStatus: ProfileStatusInfo?,
    samsungInfo: SamsungEnvironmentInfo?,
    onDismiss: () -> Unit,
    onOpenInWorkProfile: () -> Unit,
    onStartWorkProfileSetup: () -> Unit,
    onOpenSecureFolder: () -> Unit,
    onTrackAccount: () -> Unit,
    onOpenPersonal: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selected App Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AppIconThumbnail(
                    drawable = app.icon,
                    appName = app.appName,
                    packageName = app.packageName,
                    size = 52.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                CompatibilityBadge(status = app.compatibility)
            }

            // Short, Honest Explanation (no APK repackaging)
            Surface(
                color = StatusWarningSoft.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = StatusWarning,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = "Android does not allow any normal app to generate a modified clone APK without risking account bans. Use one of these real OS-isolated options for a 2nd account:",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeep
                    )
                }
            }

            // Real Action Options
            if (profileStatus?.crossProfileTargetAvailable == true || profileStatus?.isAppProfileOwner == true) {
                SheetActionRow(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Open in Work Profile",
                    subtitle = "Launch ${app.appName}'s isolated work copy",
                    highlighted = true,
                    onClick = {
                        onDismiss()
                        onOpenInWorkProfile()
                    },
                    testTag = "sheet_open_work_profile"
                )
            } else {
                SheetActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Set Up Work Profile (One-Time)",
                    subtitle = "Creates a real Android isolated space for 2nd accounts",
                    highlighted = true,
                    onClick = {
                        onDismiss()
                        onStartWorkProfileSetup()
                    },
                    testTag = "sheet_setup_work_profile"
                )
            }

            SheetActionRow(
                icon = Icons.Rounded.FolderShared,
                title = if (samsungInfo?.canOpenSecureFolderLauncher == true) {
                    "Open Samsung Secure Folder"
                } else {
                    "Samsung Secure Folder Guide"
                },
                subtitle = if (samsungInfo?.isSamsungDevice == true) {
                    "Add an extra Knox-protected copy on your Galaxy"
                } else {
                    "Samsung-only hardware isolation (view steps)"
                },
                highlighted = false,
                onClick = {
                    onDismiss()
                    onOpenSecureFolder()
                },
                testTag = "sheet_secure_folder"
            )

            SheetActionRow(
                icon = Icons.Rounded.Add,
                title = "Save Account Slot",
                subtitle = "Keep track of this 2nd account inside My Accounts",
                highlighted = false,
                onClick = {
                    onDismiss()
                    onTrackAccount()
                },
                testTag = "sheet_track_account"
            )

            SheetActionRow(
                icon = Icons.Rounded.OpenInNew,
                title = "Open Original App",
                subtitle = "Launch the copy installed in your Personal profile",
                highlighted = false,
                onClick = {
                    onDismiss()
                    onOpenPersonal()
                },
                testTag = "sheet_open_original"
            )

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = app.maxRealisticInstances,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (highlighted) ElectricBlue else Color(0xFFF8FAFC),
        border = if (highlighted) null else BorderStroke(1.dp, BorderHairline),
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
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (highlighted) Color.White.copy(alpha = 0.2f) else ElectricBlueSoft
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlighted) Color.White else ElectricBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (highlighted) Color.White else TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (highlighted) Color.White.copy(alpha = 0.85f) else TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = if (highlighted) Color.White else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
