package com.spatial.photostudio.core.model

import androidx.compose.runtime.Immutable

enum class ViewportMode(val label: String) {
    MODE_2D("2D"),
    MODE_3D("3D"),
    SPLIT_COMPARE("Split")
}

enum class CameraAnglePreset(
    val label: String,
    val yawDeg: Float,
    val pitchDeg: Float,
    val distance: Float
) {
    FRONT("Front", 0f, 0f, 2.75f),
    ISO_34("Iso 3/4", -18f, 12f, 3.25f),
    TOP_TILT("Top", 0f, 32f, 3.55f),
    LEFT("Left", -38f, 8f, 3.45f),
    RIGHT("Right", 38f, 8f, 3.45f)
}

/**
 * State of the 3D spatial viewport camera and environment.
 */
@Immutable
data class SpatialCameraState(
    val mode: ViewportMode = ViewportMode.MODE_3D,
    val yawDeg: Float = -14f,
    val pitchDeg: Float = 10f,
    val distance: Float = 3.2f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val fovDeg: Float = 44f,
    val showGrid: Boolean = true,
    val showFrameBorder: Boolean = true,
    val showDepthLayers: Boolean = true,
    val showLightRigGuide: Boolean = true,
    val splitPosition: Float = 0.5f,
    val artboardElevation: Float = 0.18f,
    val layerSpacing: Float = 0.12f
) {
    fun withPreset(preset: CameraAnglePreset): SpatialCameraState = copy(
        mode = ViewportMode.MODE_3D,
        yawDeg = preset.yawDeg,
        pitchDeg = preset.pitchDeg,
        distance = preset.distance,
        panX = 0f,
        panY = 0f
    ).clamped()

    fun clamped(): SpatialCameraState = copy(
        yawDeg = yawDeg.coerceIn(-85f, 85f),
        pitchDeg = pitchDeg.coerceIn(-75f, 75f),
        distance = distance.coerceIn(1.35f, 7.5f),
        panX = panX.coerceIn(-2.5f, 2.5f),
        panY = panY.coerceIn(-2.5f, 2.5f),
        fovDeg = fovDeg.coerceIn(28f, 70f),
        splitPosition = splitPosition.coerceIn(0.05f, 0.95f),
        artboardElevation = artboardElevation.coerceIn(0f, 0.8f),
        layerSpacing = layerSpacing.coerceIn(0.02f, 0.45f)
    )

    companion object {
        val Default3D = SpatialCameraState()
        val Flat2D = SpatialCameraState(
            mode = ViewportMode.MODE_2D,
            yawDeg = 0f,
            pitchDeg = 0f,
            distance = 2.65f,
            showGrid = false
        )
    }
}

@Immutable
data class LayerPlane(
    val id: String,
    val name: String,
    val zOffset: Float,
    val opacity: Float = 1f,
    val visible: Boolean = true
)

enum class ExportFormat(
    val label: String,
    val extension: String,
    val mimeType: String,
    val supportsQuality: Boolean
) {
    PNG("PNG (Lossless)", "png", "image/png", false),
    JPEG("JPEG (High)", "jpg", "image/jpeg", true),
    WEBP_LOSSLESS("WebP (Lossless)", "webp", "image/webp", false),
    WEBP_LOSSY("WebP (Compact)", "webp", "image/webp", true)
}

@Immutable
data class ExportConfig(
    val format: ExportFormat = ExportFormat.PNG,
    val quality: Int = 96,
    val scaleFactor: Float = 1.0f,
    val preserveOriginalResolution: Boolean = true,
    val filenamePrefix: String = "SPATIAL_EDIT"
)

@Immutable
data class AppSettings(
    val toolOrderIds: List<String> = EditorTool.defaultOrder.map { it.id },
    val hiddenToolIds: Set<String> = emptySet(),
    val prefer120Fps: Boolean = true,
    val showTelemetryHud: Boolean = true,
    val showGridIn3D: Boolean = true,
    val showArtboardFrame: Boolean = true,
    val gpuHighPrecision: Boolean = true,
    val hapticFeedback: Boolean = true,
    val autoResetCameraOn2D: Boolean = true
) {
    fun visibleTools(): List<EditorTool> = orderedTools().filterNot { it.id in hiddenToolIds }

    fun orderedTools(): List<EditorTool> {
        val mapped = toolOrderIds.mapNotNull { EditorTool.fromId(it) }.distinct()
        val missing = EditorTool.defaultOrder.filterNot { it in mapped }
        return mapped + missing
    }
}
