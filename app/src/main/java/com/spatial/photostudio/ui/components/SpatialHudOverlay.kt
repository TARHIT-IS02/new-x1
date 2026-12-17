package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.core.model.ViewportMode
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes
import java.util.Locale

/**
 * Subtle technical telemetry HUD overlaid in the top corners of the 3D viewport.
 */
@Composable
fun SpatialHudOverlay(
    camera: SpatialCameraState,
    fps: Int,
    imageWidth: Int,
    imageHeight: Int,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Resolution + Camera angles
        Row(
            modifier = Modifier
                .background(StudioColors.PanelDark.copy(alpha = 0.84f), StudioShapes.Micro)
                .border(1.dp, StudioColors.Border, StudioShapes.Micro)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageWidth > 0 && imageHeight > 0) {
                Text(
                    text = "${imageWidth}x${imageHeight}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.TextPrimary
                )
            }
            if (camera.mode == ViewportMode.MODE_3D) {
                Text(
                    text = String.format(Locale.US, "Y:%+.0f P:%+.0f", camera.yawDeg, camera.pitchDeg),
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.TextSecondary
                )
            } else if (camera.mode == ViewportMode.SPLIT_COMPARE) {
                Text(
                    text = "BEFORE / AFTER",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.TextSecondary
                )
            }
        }

        // Right: GPU FPS readout + Reset camera
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(StudioColors.PanelDark.copy(alpha = 0.84f), StudioShapes.Micro)
                    .border(1.dp, StudioColors.Border, StudioShapes.Micro)
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "GPU ${fps.coerceAtLeast(0)} FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(StudioColors.PanelDark.copy(alpha = 0.84f), StudioShapes.Micro)
                    .border(1.dp, StudioColors.Border, StudioShapes.Micro)
                    .clickable { onResetCamera() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CenterFocusStrong,
                    contentDescription = "Reset viewport camera",
                    tint = StudioColors.TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
