package com.spatial.photostudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpatialDarkColorScheme = darkColorScheme(
    primary = StudioColors.Accent,
    onPrimary = StudioColors.Background,
    secondary = StudioColors.AccentMuted,
    onSecondary = StudioColors.TextPrimary,
    background = StudioColors.Background,
    onBackground = StudioColors.TextPrimary,
    surface = StudioColors.PanelDark,
    onSurface = StudioColors.TextPrimary,
    surfaceVariant = StudioColors.PanelElevated,
    onSurfaceVariant = StudioColors.TextSecondary,
    outline = StudioColors.Border,
    outlineVariant = StudioColors.BorderStrong,
    error = StudioColors.DangerMuted,
    onError = StudioColors.Background
)

@Composable
fun SpatialPhotoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpatialDarkColorScheme,
        typography = StudioTypography,
        shapes = SpatialMaterialShapes,
        content = content
    )
}
