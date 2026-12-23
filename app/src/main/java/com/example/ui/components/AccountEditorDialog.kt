package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.BusinessAccountEntity
import com.example.domain.model.AccountStatus
import com.example.domain.model.IsolationMethod
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountEditorDialog(
    existing: BusinessAccountEntity?,
    prefill: Pair<String, String>?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long?,
        label: String,
        appName: String,
        packageName: String,
        method: IsolationMethod,
        status: AccountStatus,
        businessRole: String,
        notes: String
    ) -> Unit
) {
    var label by remember(existing, prefill) {
        mutableStateOf(existing?.label ?: "")
    }
    var appName by remember(existing, prefill) {
        mutableStateOf(existing?.appName ?: prefill?.first ?: "WhatsApp Business")
    }
    var packageName by remember(existing, prefill) {
        mutableStateOf(existing?.packageName ?: prefill?.second ?: "com.whatsapp.w4b")
    }
    var businessRole by remember(existing) {
        mutableStateOf(existing?.businessRole ?: "")
    }
    var notes by remember(existing) {
        mutableStateOf(existing?.notes ?: "")
    }
    var selectedMethod by remember(existing) {
        mutableStateOf(
            existing?.isolationMethod?.let { name ->
                IsolationMethod.entries.firstOrNull { it.name == name }
            } ?: IsolationMethod.WORK_PROFILE
        )
    }
    var selectedStatus by remember(existing) {
        mutableStateOf(
            existing?.status?.let { name ->
                AccountStatus.entries.firstOrNull { it.name == name }
            } ?: AccountStatus.PLANNED
        )
    }
    var showError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (existing == null) "Track Business Account" else "Edit Tracked Account",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyDeep
                )
                Text(
                    text = "Local label only — never enter passwords, OTP codes, or private chat details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        showError = false
                    },
                    label = { Text("Account Label (e.g., Retail Sales Line)") },
                    singleLine = true,
                    isError = showError && label.isBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_label_input")
                )

                OutlinedTextField(
                    value = appName,
                    onValueChange = {
                        appName = it
                        showError = false
                    },
                    label = { Text("Application Name") },
                    singleLine = true,
                    isError = showError && appName.isBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_app_name_input")
                )

                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Package Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_package_input")
                )

                OutlinedTextField(
                    value = businessRole,
                    onValueChange = { businessRole = it },
                    label = { Text("Team / Brand Purpose (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Isolation Environment",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyDeep
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IsolationMethod.entries.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlueSoft,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
                }

                Text(
                    text = "Setup Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyDeep
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AccountStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlueSoft,
                                selectedLabelColor = NavyDeep
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Local Notes (No passwords/codes)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showError) {
                    Text(
                        text = "Account label and application name are required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("account_dialog_cancel")
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (label.isBlank() || appName.isBlank()) {
                                showError = true
                            } else {
                                onSave(
                                    existing?.id,
                                    label,
                                    appName,
                                    packageName,
                                    selectedMethod,
                                    selectedStatus,
                                    businessRole,
                                    notes
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.testTag("account_dialog_save")
                    ) {
                        Text(if (existing == null) "Save Locally" else "Update")
                    }
                }
            }
        }
    }
}
