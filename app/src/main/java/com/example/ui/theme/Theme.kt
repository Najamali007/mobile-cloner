package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Intentionally anchored on Dark Navy headers/surfaces with crisp White cards & Electric Blue accents
// matching the user's explicit visual specification.
private val BusinessColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = NavyDeep,
    secondary = NavyPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6F7),
    onSecondaryContainer = NavyDeep,
    tertiary = SkyAccent,
    onTertiary = NavyDeep,
    tertiaryContainer = SkySoft,
    onTertiaryContainer = NavyInk,
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = Color(0xFFCBD5E1),
    outlineVariant = BorderHairline,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorSoft,
    onErrorContainer = Color(0xFF7F1D1D),
)

@Composable
fun MultiBusinessClonerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BusinessColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
