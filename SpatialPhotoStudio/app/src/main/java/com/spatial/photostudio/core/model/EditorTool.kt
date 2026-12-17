package com.spatial.photostudio.core.model

import androidx.compose.runtime.Immutable

/**
 * Available editing tools shown in the customizable bottom dock.
 * Users can hide/unhide and reorder any tool manually from Settings.
 */
enum class EditorTool(
    val id: String,
    val label: String,
    val category: String,
    val description: String
) {
    LIGHT(
        id = "light",
        label = "Light",
        category = "Tone",
        description = "Exposure, brightness, contrast, highlights, shadows, whites, blacks"
    ),
    COLOR(
        id = "color",
        label = "Color",
        category = "Grading",
        description = "Temperature, tint, saturation, vibrance, hue shift"
    ),
    SPLIT_TONE(
        id = "split_tone",
        label = "Grade",
        category = "Grading",
        description = "Shadow and highlight split toning with gamma control"
    ),
    DETAIL(
        id = "detail",
        label = "Detail",
        category = "Optics",
        description = "Sharpen, clarity, dehaze, film grain, chromatic aberration"
    ),
    OPTICS(
        id = "optics",
        label = "Optics",
        category = "Optics",
        description = "Vignette falloff and monochrome mix"
    ),
    RELIGHT_3D(
        id = "relight_3d",
        label = "Relight",
        category = "3D Space",
        description = "GPU 3D directional lighting rig using normal-mapped relief depth"
    ),
    TRANSFORM(
        id = "transform",
        label = "Transform",
        category = "Geometry",
        description = "Rotation, horizontal/vertical flip, zoom crop"
    ),
    LAYERS_3D(
        id = "layers_3d",
        label = "Planes",
        category = "3D Space",
        description = "Spatial Z-depth layer stacking, glass frame, and elevation"
    ),
    PRESETS(
        id = "presets",
        label = "Looks",
        category = "Grading",
        description = "Instant calibrated photographic color profiles"
    );

    companion object {
        val defaultOrder: List<EditorTool> = entries.toList()

        fun fromId(id: String): EditorTool? = entries.find { it.id == id }
    }
}

@Immutable
data class ColorPreset(
    val id: String,
    val name: String,
    val transform: (AdjustmentState) -> AdjustmentState
)

object PresetLibrary {
    val presets: List<ColorPreset> = listOf(
        ColorPreset("neutral", "Neutral") { AdjustmentState.Neutral },
        ColorPreset("slate", "Slate") {
            it.copy(
                contrast = 1.18f,
                saturation = 0.72f,
                temperature = -0.18f,
                shadows = 0.08f,
                highlights = -0.12f,
                clarity = 0.22f
            )
        },
        ColorPreset("warm_film", "Warm Film") {
            it.copy(
                exposure = 0.08f,
                contrast = 1.08f,
                temperature = 0.24f,
                saturation = 0.92f,
                splitShadowHue = 215f,
                splitShadowAmt = 0.14f,
                splitHighlightHue = 38f,
                splitHighlightAmt = 0.18f,
                grain = 0.18f,
                vignette = 0.16f
            )
        },
        ColorPreset("noir", "Noir Mono") {
            it.copy(
                monochromeMix = 1f,
                contrast = 1.32f,
                blacks = -0.12f,
                highlights = -0.1f,
                clarity = 0.35f,
                grain = 0.24f,
                vignette = 0.28f
            )
        },
        ColorPreset("studio_relief", "3D Relief") {
            it.copy(
                contrast = 1.12f,
                clarity = 0.28f,
                lightEnabled = true,
                lightIntensity = 0.55f,
                lightAzimuthDeg = 42f,
                lightElevationDeg = 40f,
                lightSpecularity = 0.35f,
                reliefDepth = 0.65f
            )
        },
        ColorPreset("muted_arch", "Archival") {
            it.copy(
                contrast = 0.92f,
                saturation = 0.6f,
                whites = -0.12f,
                blacks = 0.14f,
                temperature = 0.1f,
                grain = 0.15f
            )
        }
    )
}
