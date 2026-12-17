package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.core.model.ViewportMode
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes

/**
 * Top studio command strip: Import, 2D/3D/Split switcher, Undo/Redo, Export, Settings.
 */
@Composable
fun TopActionBar(
    viewportMode: ViewportMode,
    canUndo: Boolean,
    canRedo: Boolean,
    hasImage: Boolean,
    onImportClick: () -> Unit,
    onModeSelected: (ViewportMode) -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onExportClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(StudioColors.PanelDark)
            .border(width = 1.dp, color = StudioColors.Border)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Import + Undo/Redo
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoxIconButton(
                icon = Icons.Outlined.AddPhotoAlternate,
                contentDescription = "Import photo",
                enabled = true,
                onClick = onImportClick
            )
            BoxIconButton(
                icon = Icons.AutoMirrored.Outlined.Undo,
                contentDescription = "Undo",
                enabled = canUndo,
                onClick = onUndoClick
            )
            BoxIconButton(
                icon = Icons.AutoMirrored.Outlined.Redo,
                contentDescription = "Redo",
                enabled = canRedo,
                onClick = onRedoClick
            )
        }

        // Center: 2D / 3D / Split Mode Switcher
        Row(
            modifier = Modifier
                .background(StudioColors.Background, StudioShapes.Small)
                .border(1.dp, StudioColors.Border, StudioShapes.Small)
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ViewportMode.entries.forEach { mode ->
                val selected = mode == viewportMode
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) StudioColors.PanelActive else StudioColors.Background,
                            StudioShapes.Micro
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) StudioColors.BorderStrong else StudioColors.Background,
                            shape = StudioShapes.Micro
                        )
                        .clickable { onModeSelected(mode) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) StudioColors.TextPrimary else StudioColors.TextSecondary
                    )
                }
            }
        }

        // Right: Export + Settings
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoxIconButton(
                icon = Icons.Outlined.IosShare,
                contentDescription = "Export image",
                enabled = hasImage,
                onClick = onExportClick
            )
            BoxIconButton(
                icon = Icons.Outlined.Settings,
                contentDescription = "Settings",
                enabled = true,
                onClick = onSettingsClick
            )
        }
    }
}

@Composable
private fun BoxIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .background(StudioColors.PanelElevated, StudioShapes.Small)
            .border(1.dp, StudioColors.Border, StudioShapes.Small)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) StudioColors.TextPrimary else StudioColors.TextTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}
