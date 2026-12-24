package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.BusinessAccountEntity
import com.example.domain.model.InstalledAppInfo
import com.example.domain.model.IsolationMethod
import com.example.domain.model.SlotBadgeColor
import com.example.domain.model.SlotBadgeIcon
import com.example.domain.model.SlotNameValidator
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCloneSlotDialog(
    installedApps: List<InstalledAppInfo>,
    existingSlot: BusinessAccountEntity?,
    workProfileReady: Boolean = false,
    secureFolderReady: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        label: String,
        appName: String,
        packageName: String,
        method: IsolationMethod,
        badgeIcon: SlotBadgeIcon,
        badgeColor: SlotBadgeColor,
        pinToHome: Boolean
    ) -> Unit
) {
    var selectedApp by remember(existingSlot, installedApps) {
        mutableStateOf(
            if (existingSlot != null) {
                installedApps.firstOrNull { it.packageName == existingSlot.packageName }
                    ?: InstalledAppInfo(
                        packageName = existingSlot.packageName,
                        appName = existingSlot.appName,
                        versionName = "—"
                    )
            } else {
                null
            }
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var customName by remember(existingSlot) {
        mutableStateOf(SlotNameValidator.sanitize(existingSlot?.label.orEmpty()))
    }
    var badgeIcon by remember(existingSlot) {
        mutableStateOf(SlotBadgeIcon.fromName(existingSlot?.badgeIcon))
    }
    var badgeColor by remember(existingSlot) {
        mutableStateOf(SlotBadgeColor.fromName(existingSlot?.badgeColor))
    }
    var space by remember(existingSlot, workProfileReady, secureFolderReady) {
        mutableStateOf(
            existingSlot?.isolationMethod?.let { m ->
                IsolationMethod.entries.firstOrNull { it.name == m }
            } ?: when {
                workProfileReady -> IsolationMethod.WORK_PROFILE
                secureFolderReady -> IsolationMethod.SAMSUNG_SECURE_FOLDER
                else -> IsolationMethod.PERSONAL_PROFILE
            }
        )
    }
    var pinToHome by remember(existingSlot) {
        mutableStateOf(existingSlot == null)
    }
    var showNameError by remember { mutableStateOf(false) }

    val filteredApps = remember(installedApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) installedApps
        else installedApps.filter {
            it.appName.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            if (selectedApp == null) {
                // Step 1: Fast app selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pick an App",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyDeep
                        )
                        TextButton(onClick = onDismiss) {
                            Text("Close")
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search installed apps…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slot_picker_search")
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = filteredApps,
                            key = { it.packageName },
                            contentType = { "picker_app" }
                        ) { app ->
                            Surface(
                                onClick = {
                                    selectedApp = app
                                    if (customName.isBlank()) {
                                        customName = SlotNameValidator.sanitize(
                                            app.appName.filter { it.isLetterOrDigit() }.take(4) + "2"
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pick_app_${app.packageName}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AppIconThumbnail(
                                        drawable = app.icon,
                                        appName = app.appName,
                                        packageName = app.packageName,
                                        size = 44.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.appName,
                                            style = MaterialTheme.typography.titleSmall,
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
                                }
                            }
                        }
                    }
                }
            } else {
                // Step 2: 5-char name + custom badge icon + color + real OS space
                val app = selectedApp!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (existingSlot == null) {
                            IconButton(onClick = { selectedApp = null }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to apps"
                                )
                            }
                        }
                        Text(
                            text = if (existingSlot == null) "Customize Slot" else "Edit Slot",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyDeep
                        )
                    }

                    // Live Badged Icon Preview
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.size(68.dp)) {
                                AppIconThumbnail(
                                    drawable = app.icon,
                                    appName = app.appName,
                                    packageName = app.packageName,
                                    size = 60.dp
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
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = customName.ifBlank { "NAME" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyDeep
                            )
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Strict 5-character alphanumeric name input
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { raw ->
                            customName = SlotNameValidator.sanitize(raw)
                            showNameError = false
                        },
                        label = { Text("Custom Name (max 5 letters/numbers)") },
                        placeholder = { Text("WA2") },
                        supportingText = {
                            Text("${customName.length}/${SlotNameValidator.MAX_LENGTH} • Shortcut label only (app itself unchanged)")
                        },
                        singleLine = true,
                        isError = showNameError,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slot_name_5char_input")
                    )

                    // Badge Icon picker
                    Text(
                        text = "Badge Icon",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SlotBadgeIcon.entries.forEach { option ->
                            val selected = badgeIcon == option
                            Surface(
                                onClick = { badgeIcon = option },
                                shape = CircleShape,
                                color = if (selected) badgeColor.color else Color(0xFFF1F5F9),
                                border = if (selected) BorderStroke(2.dp, NavyDeep) else null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("badge_icon_${option.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.label,
                                        tint = if (selected) Color.White else NavyDeep,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Badge Color picker
                    Text(
                        text = "Badge Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SlotBadgeColor.entries.forEach { colorOption ->
                            val selected = badgeColor == colorOption
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { badgeColor = colorOption }
                                    .testTag("badge_color_${colorOption.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colorOption.color)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) NavyDeep else Color.White,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = colorOption.label,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Real OS Isolation Space selector
                    Text(
                        text = "Account Space",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            IsolationMethod.PERSONAL_PROFILE,
                            IsolationMethod.WORK_PROFILE,
                            IsolationMethod.SAMSUNG_SECURE_FOLDER
                        ).forEach { m ->
                            val chipLabel = when (m) {
                                IsolationMethod.PERSONAL_PROFILE -> "Main App (Ready)"
                                IsolationMethod.WORK_PROFILE ->
                                    if (workProfileReady) "Work (Ready)" else "Work (Setup)"
                                IsolationMethod.SAMSUNG_SECURE_FOLDER ->
                                    if (secureFolderReady) "Secure (Ready)" else "Secure (Setup)"
                                else -> m.shortLabel
                            }
                            FilterChip(
                                selected = space == m,
                                onClick = { space = m },
                                label = { Text(chipLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlueSoft,
                                    selectedLabelColor = NavyDeep
                                )
                            )
                        }
                    }
                    Text(
                        text = when (space) {
                            IsolationMethod.PERSONAL_PROFILE ->
                                "Opens your installed app directly. Best for instant launch and home-screen shortcut."
                            IsolationMethod.WORK_PROFILE ->
                                "Opens a separate copy only if that app is installed inside Android Work Profile."
                            IsolationMethod.SAMSUNG_SECURE_FOLDER ->
                                "Opens Samsung Secure Folder if enabled. Android blocks direct launch into apps inside it."
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    // Pin custom icon shortcut to Home Screen
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pinToHome = !pinToHome }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = pinToHome,
                            onCheckedChange = { pinToHome = it },
                            modifier = Modifier.testTag("pin_to_home_checkbox")
                        )
                        Icon(
                            imageVector = Icons.Rounded.AddToHomeScreen,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add badged icon to Home Screen",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }

                    if (showNameError) {
                        Text(
                            text = "Enter 1 to 5 letters or numbers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                if (!SlotNameValidator.isValid(customName)) {
                                    showNameError = true
                                } else {
                                    onSave(
                                        existingSlot?.id,
                                        customName,
                                        app.appName,
                                        app.packageName,
                                        space,
                                        badgeIcon,
                                        badgeColor,
                                        pinToHome
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_slot_button")
                        ) {
                            Text(if (existingSlot == null) "Save" else "Update")
                        }
                    }
                }
            }
        }
    }
}
