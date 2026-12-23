package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.compatibility.AppCompatibilityChecker
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.NavyHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TransparencyNoticeBanner
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusNeutralSoft
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessSoft
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompatibilityCheckerScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCheckPackage: (String) -> Unit,
    onTrackFromReport: (appName: String, pkg: String) -> Unit
) {
    val presetPackages = listOf(
        "WhatsApp Business" to "com.whatsapp.w4b",
        "WhatsApp" to "com.whatsapp",
        "Telegram" to "org.telegram.messenger",
        "Slack" to "com.slack",
        "Teams" to "com.microsoft.teams",
        "Gmail" to "com.google.android.gm",
        "Instagram" to "com.instagram.android",
        "Signal" to "org.thoughtcrime.securesms"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Compatibility Checker",
            subtitle = "Assess legitimate Android isolation methods",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WhiteCard {
                    Text(
                        text = "Inspect a Package Name",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter an Android package ID or tap a popular business app below to check realistic profile isolation limits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.checkerQuery,
                        onValueChange = onQueryChange,
                        label = { Text("Package Name") },
                        placeholder = { Text("com.whatsapp.w4b") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = BorderHairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checker_package_input")
                    )

                    val isValidFormat = AppCompatibilityChecker.isValidPackageFormat(uiState.checkerQuery)
                    if (uiState.checkerQuery.isNotBlank() && !isValidFormat) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tip: Android package names usually follow reverse-domain syntax (e.g., com.whatsapp.w4b).",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusWarning
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onCheckPackage(uiState.checkerQuery) },
                        enabled = uiState.checkerQuery.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("checker_run_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FactCheck,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run Compatibility Check")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Quick Business Presets",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyDeep
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presetPackages.forEach { (label, pkg) ->
                            FilterChip(
                                selected = uiState.checkerQuery.equals(pkg, ignoreCase = true),
                                onClick = { onCheckPackage(pkg) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlueSoft,
                                    selectedLabelColor = NavyDeep
                                )
                            )
                        }
                    }
                }
            }

            uiState.checkerReport?.let { report ->
                item {
                    WhiteCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = report.appName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = report.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                )
                            }
                            CompatibilityBadge(status = report.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = report.category.label,
                                backgroundColor = StatusNeutralSoft,
                                contentColor = NavyDeep
                            )
                            StatusPill(
                                text = if (report.isInstalled) "Installed & Visible" else "Not Detected Locally",
                                backgroundColor = if (report.isInstalled) StatusSuccessSoft else StatusNeutralSoft,
                                contentColor = if (report.isInstalled) StatusSuccess else TextSecondary,
                                icon = if (report.isInstalled) Icons.Rounded.CheckCircle else Icons.Rounded.Info
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = BorderHairline)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Realistic Instance Capacity",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.realisticLimitSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Supported Isolation Methods",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            report.supportedMethods.forEach { method ->
                                StatusPill(
                                    text = method.label,
                                    backgroundColor = ElectricBlueSoft,
                                    contentColor = NavyDeep
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Technical Assessment",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.technicalNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Important Limitations & Safety",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            report.securityCaveats.forEach { caveat ->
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
                                        text = caveat,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onTrackFromReport(report.appName, report.packageName) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("checker_track_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Track Account for ${report.appName}")
                        }
                    }
                }
            }

            item {
                TransparencyNoticeBanner(
                    title = "No APK Repackaging",
                    text = "Compatibility checks are based on official Android isolation rules. Multi Business Cloner never bypasses signature verification, Play Integrity, or WhatsApp Terms of Service."
                )
            }
        }
    }
}
