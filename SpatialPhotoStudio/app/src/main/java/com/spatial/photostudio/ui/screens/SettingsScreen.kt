package com.spatial.photostudio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.ui.components.SpatialIcons
import com.spatial.photostudio.ui.state.EditorViewModel
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes

/**
 * Full manual control Settings screen:
 * - Hide / unhide individual editing tools
 * - Reorder dock tool positions (Move Up / Down)
 * - Toggle 120fps refresh preference, telemetry HUD, 3D grid, artboard frame, haptics
 */
@Composable
fun SettingsScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val settings = state.settings
    val orderedTools = settings.orderedTools()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Background)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(StudioColors.PanelDark)
                .border(1.dp, StudioColors.Border)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(StudioColors.PanelElevated, StudioShapes.Small)
                        .border(1.dp, StudioColors.Border, StudioShapes.Small)
                        .clickable(onClick = onNavigateBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = StudioColors.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "STUDIO SETTINGS",
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioColors.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .background(StudioColors.PanelElevated, StudioShapes.Small)
                    .border(1.dp, StudioColors.Border, StudioShapes.Small)
                    .clickable { viewModel.resetSettings() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionLabel("GPU & VIEWPORT")

            SettingSwitchRow(
                title = "Prefer 120 FPS Display Mode",
                subtitle = "Requests highest available display refresh rate",
                checked = settings.prefer120Fps,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(prefer120Fps = v) } }
            )
            SettingSwitchRow(
                title = "Telemetry HUD Overlay",
                subtitle = "Display resolution, camera yaw/pitch, and GPU FPS",
                checked = settings.showTelemetryHud,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showTelemetryHud = v) } }
            )
            SettingSwitchRow(
                title = "3D Reference Floor Grid",
                subtitle = "Render spatial wireframe grid underneath artboard",
                checked = settings.showGridIn3D,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showGridIn3D = v) } }
            )
            SettingSwitchRow(
                title = "Artboard Frame Border",
                subtitle = "Crisp hairline bounding box around canvas",
                checked = settings.showArtboardFrame,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showArtboardFrame = v) } }
            )
            SettingSwitchRow(
                title = "Auto-Reset Camera on 2D Mode",
                subtitle = "Center viewport flat when switching from 3D to 2D",
                checked = settings.autoResetCameraOn2D,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(autoResetCameraOn2D = v) } }
            )
            SettingSwitchRow(
                title = "Haptic Feedback",
                subtitle = "Subtle tactile detent on slider reset",
                checked = settings.hapticFeedback,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(hapticFeedback = v) } }
            )

            SectionLabel("TOOL DOCK ORDER & VISIBILITY")

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                orderedTools.forEachIndexed { index, tool ->
                    val isVisible = tool.id !in settings.hiddenToolIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioColors.PanelElevated, StudioShapes.Small)
                            .border(
                                1.dp,
                                if (isVisible) StudioColors.Border else StudioColors.PanelDark,
                                StudioShapes.Small
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = SpatialIcons.forTool(tool),
                                contentDescription = tool.label,
                                tint = if (isVisible) StudioColors.Accent else StudioColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = tool.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isVisible) StudioColors.TextPrimary else StudioColors.TextTertiary
                                )
                                Text(
                                    text = tool.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioColors.TextTertiary
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallSquareAction(
                                icon = Icons.Outlined.ArrowUpward,
                                contentDescription = "Move up",
                                enabled = index > 0,
                                onClick = { viewModel.moveTool(tool.id, -1) }
                            )
                            SmallSquareAction(
                                icon = Icons.Outlined.ArrowDownward,
                                contentDescription = "Move down",
                                enabled = index < orderedTools.lastIndex,
                                onClick = { viewModel.moveTool(tool.id, +1) }
                            )
                            SmallSquareAction(
                                icon = if (isVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (isVisible) "Hide tool" else "Show tool",
                                enabled = true,
                                onClick = { viewModel.toggleToolVisibility(tool.id) }
                            )
                        }
                    }
                }
            }

            SectionLabel("EDITS")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.PanelElevated, StudioShapes.Small)
                    .border(1.dp, StudioColors.Border, StudioShapes.Small)
                    .clickable {
                        viewModel.resetAllAdjustments()
                        onNavigateBack()
                    }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Reset All Photo Adjustments",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.DangerMuted
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = StudioColors.TextSecondary,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioColors.PanelElevated, StudioShapes.Small)
            .border(1.dp, StudioColors.Border, StudioShapes.Small)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioColors.TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = StudioColors.Background,
                checkedTrackColor = StudioColors.Accent,
                uncheckedThumbColor = StudioColors.TextSecondary,
                uncheckedTrackColor = StudioColors.PanelDark
            )
        )
    }
}

@Composable
private fun SmallSquareAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(StudioColors.PanelDark, StudioShapes.Micro)
            .border(1.dp, StudioColors.Border, StudioShapes.Micro)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) StudioColors.TextPrimary else StudioColors.TextTertiary,
            modifier = Modifier.size(16.dp)
        )
    }
}
