package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.core.model.AdjustmentState
import com.spatial.photostudio.core.model.CameraAnglePreset
import com.spatial.photostudio.core.model.ColorPreset
import com.spatial.photostudio.core.model.EditorTool
import com.spatial.photostudio.core.model.PresetLibrary
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes
import java.util.Locale

/**
 * Context-sensitive boxy inspector panel housing sliders, category reset, presets, and 3D camera presets.
 */
@Composable
fun AdjustmentInspector(
    activeTool: EditorTool,
    adjustments: AdjustmentState,
    camera: SpatialCameraState,
    enableHaptics: Boolean,
    onAdjustmentChange: (Boolean, (AdjustmentState) -> AdjustmentState) -> Unit,
    onCommitUndo: (AdjustmentState) -> Unit,
    onCameraChange: ((SpatialCameraState) -> SpatialCameraState) -> Unit,
    onApplyPreset: (ColorPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    var gestureStartSnapshot by remember(activeTool) { mutableStateOf<AdjustmentState?>(null) }

    fun beginDrag() {
        if (gestureStartSnapshot == null) gestureStartSnapshot = adjustments
    }

    fun endDrag() {
        gestureStartSnapshot?.let { onCommitUndo(it) }
        gestureStartSnapshot = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp, max = 208.dp)
            .background(StudioColors.PanelDark)
            .border(1.dp, StudioColors.Border)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Inspector header with category reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activeTool.category.uppercase(Locale.US)} / ${activeTool.label.uppercase(Locale.US)}",
                style = MaterialTheme.typography.titleSmall,
                color = StudioColors.TextSecondary
            )
            if (activeTool != EditorTool.LAYERS_3D) {
                Row(
                    modifier = Modifier
                        .background(StudioColors.PanelElevated, StudioShapes.Micro)
                        .border(1.dp, StudioColors.Border, StudioShapes.Micro)
                        .clickable { onAdjustmentChange(true) { it.resetForTool(activeTool) } }
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = "Reset ${activeTool.label}",
                        tint = StudioColors.TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "RESET",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioColors.TextSecondary
                    )
                }
            }
        }

        when (activeTool) {
            EditorTool.LIGHT -> {
                PrecisionSlider("Exposure", adjustments.exposure, -2f..2f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(exposure = v) } },
                    ::endDrag, enableHaptics, { String.format(Locale.US, "%+.2f EV", it) })
                PrecisionSlider("Brightness", adjustments.brightness, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(brightness = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Contrast", adjustments.contrast, 0.25f..2f, 1f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(contrast = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Highlights", adjustments.highlights, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(highlights = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Shadows", adjustments.shadows, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(shadows = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Whites", adjustments.whites, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(whites = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Blacks", adjustments.blacks, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(blacks = v) } },
                    ::endDrag, enableHaptics)
            }

            EditorTool.COLOR -> {
                PrecisionSlider("Temperature", adjustments.temperature, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(temperature = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Tint", adjustments.tint, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(tint = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Saturation", adjustments.saturation, 0f..2f, 1f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(saturation = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Vibrance", adjustments.vibrance, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(vibrance = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Hue Shift", adjustments.hueShift, -180f..180f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(hueShift = v) } },
                    ::endDrag, enableHaptics, { String.format(Locale.US, "%+.0f deg", it) })
            }

            EditorTool.SPLIT_TONE -> {
                PrecisionSlider("Gamma", adjustments.gamma, 0.4f..2.2f, 1f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(gamma = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Shadow Hue", adjustments.splitShadowHue, 0f..360f, 220f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(splitShadowHue = v) } },
                    ::endDrag, enableHaptics, { "${it.toInt()} deg" })
                PrecisionSlider("Shadow Tone", adjustments.splitShadowAmt, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(splitShadowAmt = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Highlight Hue", adjustments.splitHighlightHue, 0f..360f, 40f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(splitHighlightHue = v) } },
                    ::endDrag, enableHaptics, { "${it.toInt()} deg" })
                PrecisionSlider("Highlight Tone", adjustments.splitHighlightAmt, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(splitHighlightAmt = v) } },
                    ::endDrag, enableHaptics)
            }

            EditorTool.DETAIL -> {
                PrecisionSlider("Sharpen", adjustments.sharpen, 0f..2f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(sharpen = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Clarity", adjustments.clarity, -1f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(clarity = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Dehaze", adjustments.dehaze, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(dehaze = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Film Grain", adjustments.grain, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(grain = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Chromatic Shift", adjustments.chromaticAberration, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(chromaticAberration = v) } },
                    ::endDrag, enableHaptics)
            }

            EditorTool.OPTICS -> {
                PrecisionSlider("Vignette", adjustments.vignette, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(vignette = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Monochrome Mix", adjustments.monochromeMix, 0f..1f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(monochromeMix = v) } },
                    ::endDrag, enableHaptics)
            }

            EditorTool.RELIGHT_3D -> {
                ToggleRow("Enable 3D Relight Rig", adjustments.lightEnabled) { enabled ->
                    onAdjustmentChange(true) { it.copy(lightEnabled = enabled) }
                }
                ToggleRow("Show 3D Light Arm Guide", camera.showLightRigGuide) { visible ->
                    onCameraChange { it.copy(showLightRigGuide = visible) }
                }
                PrecisionSlider("Light Intensity", adjustments.lightIntensity, 0f..1.5f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(lightIntensity = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Azimuth Angle", adjustments.lightAzimuthDeg, -180f..180f, 38f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(lightAzimuthDeg = v) } },
                    ::endDrag, enableHaptics, { String.format(Locale.US, "%+.0f deg", it) })
                PrecisionSlider("Elevation Angle", adjustments.lightElevationDeg, 5f..85f, 48f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(lightElevationDeg = v) } },
                    ::endDrag, enableHaptics, { "${it.toInt()} deg" })
                PrecisionSlider("Relief Depth", adjustments.reliefDepth, 0f..1.5f, 0.35f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(reliefDepth = v) } },
                    ::endDrag, enableHaptics)
                PrecisionSlider("Specularity", adjustments.lightSpecularity, 0f..1f, 0.25f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(lightSpecularity = v) } },
                    ::endDrag, enableHaptics)
            }

            EditorTool.TRANSFORM -> {
                PrecisionSlider("Rotation", adjustments.rotationDeg, -180f..180f, 0f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(rotationDeg = v) } },
                    ::endDrag, enableHaptics, { String.format(Locale.US, "%+.1f deg", it) })
                PrecisionSlider("Zoom Crop", adjustments.cropZoom, 1f..3f, 1f,
                    { v -> beginDrag(); onAdjustmentChange(false) { it.copy(cropZoom = v) } },
                    ::endDrag, enableHaptics, { String.format(Locale.US, "%.2fx", it) })
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActionBoxButton(
                        label = "Flip Horizontal",
                        active = adjustments.flipHorizontal,
                        onClick = { onAdjustmentChange(true) { it.copy(flipHorizontal = !it.flipHorizontal) } },
                        modifier = Modifier.weight(1f)
                    )
                    ActionBoxButton(
                        label = "Flip Vertical",
                        active = adjustments.flipVertical,
                        onClick = { onAdjustmentChange(true) { it.copy(flipVertical = !it.flipVertical) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            EditorTool.LAYERS_3D -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CameraAnglePreset.entries.forEach { preset ->
                        ActionBoxButton(
                            label = preset.label,
                            active = false,
                            onClick = { onCameraChange { it.withPreset(preset) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                ToggleRow("Show Spatial Planes", camera.showDepthLayers) { visible ->
                    onCameraChange { it.copy(showDepthLayers = visible) }
                }
                PrecisionSlider("Artboard Elevation", camera.artboardElevation, 0f..0.8f, 0.18f,
                    { v -> onCameraChange { it.copy(artboardElevation = v) } },
                    enableHaptics = enableHaptics)
                PrecisionSlider("Plane Z-Spacing", camera.layerSpacing, 0.02f..0.45f, 0.12f,
                    { v -> onCameraChange { it.copy(layerSpacing = v) } },
                    enableHaptics = enableHaptics)
                PrecisionSlider("Camera FOV", camera.fovDeg, 28f..70f, 44f,
                    { v -> onCameraChange { it.copy(fovDeg = v) } },
                    enableHaptics = enableHaptics,
                    formatValue = { "${it.toInt()} deg" })
            }

            EditorTool.PRESETS -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PresetLibrary.presets.chunked(3).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                ActionBoxButton(
                                    label = preset.name,
                                    active = false,
                                    onClick = { onApplyPreset(preset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioColors.PanelElevated, StudioShapes.Small)
            .border(1.dp, StudioColors.Border, StudioShapes.Small)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelMedium,
            color = StudioColors.TextPrimary
        )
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
private fun ActionBoxButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                if (active) StudioColors.PanelActive else StudioColors.PanelElevated,
                StudioShapes.Small
            )
            .border(
                width = 1.dp,
                color = if (active) StudioColors.Accent else StudioColors.Border,
                shape = StudioShapes.Small
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) StudioColors.TextPrimary else StudioColors.TextSecondary
        )
    }
}
