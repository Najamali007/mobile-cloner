package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.storage.formatBytes
import com.example.ui.components.NavyHeader
import com.example.ui.components.TransparencyNoticeBanner
import com.example.ui.components.WhiteCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StorageInfoScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onClearCache: () -> Unit
) {
    val storage = uiState.storageSnapshot
    val usedFraction = if (storage != null && storage.totalDeviceBytes > 0L) {
        (storage.usedDeviceBytes.toFloat() / storage.totalDeviceBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NavyHeader(
            title = "Storage Information",
            subtitle = "Real StatFs device metrics & local database",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("storage_refresh_button")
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
                        text = "Internal Device Storage",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${(usedFraction * 100).toInt()}% used",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyDeep
                    )
                    Text(
                        text = if (storage != null) {
                            "${formatBytes(storage.usedDeviceBytes)} used of ${formatBytes(storage.totalDeviceBytes)}"
                        } else {
                            "Calculating storage…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                    ) {
                        val radius = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(
                            color = SurfaceMuted,
                            size = size,
                            cornerRadius = radius
                        )
                        if (usedFraction > 0f) {
                            drawRoundRect(
                                color = ElectricBlue,
                                size = Size(size.width * usedFraction, size.height),
                                cornerRadius = radius
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Available Free Space",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = storage?.let { formatBytes(it.availableDeviceBytes) } ?: "—",
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricBlue
                        )
                    }
                }
            }

            item {
                WhiteCard {
                    Text(
                        text = "Multi Business Cloner Footprint",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    StorageRow(
                        label = "Local Room Database",
                        value = storage?.let { formatBytes(it.appDatabaseBytes) } ?: "—"
                    )
                    HorizontalDivider(color = BorderHairline)
                    StorageRow(
                        label = "Tracked Account Entries",
                        value = (storage?.trackedAccountsCount ?: uiState.accounts.size).toString()
                    )
                    HorizontalDivider(color = BorderHairline)
                    StorageRow(
                        label = "App Cache Directory",
                        value = storage?.let { formatBytes(it.appCacheBytes) } ?: "—"
                    )
                    HorizontalDivider(color = BorderHairline)
                    StorageRow(
                        label = "Internal Files Directory",
                        value = storage?.let { formatBytes(it.appFilesBytes) } ?: "—"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onClearCache,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("storage_clear_cache_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear App Cache")
                    }
                }
            }

            item {
                TransparencyNoticeBanner(
                    title = "Android Storage Sandbox",
                    text = storage?.permissionBoundaryNote
                        ?: "Android prevents third-party apps from reading private data belonging to WhatsApp or other apps."
                )
            }
        }
    }
}

@Composable
private fun StorageRow(label: String, value: String) {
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
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
    }
}
