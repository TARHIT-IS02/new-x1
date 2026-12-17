package com.spatial.photostudio.core.model

import androidx.compose.runtime.Immutable

/**
 * Complete GPU shader parameter set for non-destructive photo editing.
 * Every parameter maps directly to a GLSL ES 3.0 uniform on the GPU.
 */
@Immutable
data class AdjustmentState(
    // Tone & Exposure
    val exposure: Float = 0f,        // -2.0 .. +2.0 EV
    val brightness: Float = 0f,      // -1.0 .. +1.0
    val contrast: Float = 1f,        // 0.25 .. 2.0
    val highlights: Float = 0f,      // -1.0 .. +1.0
    val shadows: Float = 0f,         // -1.0 .. +1.0
    val whites: Float = 0f,          // -1.0 .. +1.0
    val blacks: Float = 0f,          // -1.0 .. +1.0
    val gamma: Float = 1f,           // 0.4 .. 2.2

    // Color & Grading
    val temperature: Float = 0f,     // -1.0 (cool) .. +1.0 (warm)
    val tint: Float = 0f,            // -1.0 (green) .. +1.0 (magenta)
    val saturation: Float = 1f,      // 0.0 .. 2.0
    val vibrance: Float = 0f,        // -1.0 .. +1.0
    val hueShift: Float = 0f,        // -180 .. +180 degrees
    val splitShadowHue: Float = 220f,// 0 .. 360
    val splitShadowAmt: Float = 0f,  // 0 .. 1
    val splitHighlightHue: Float = 40f, // 0 .. 360
    val splitHighlightAmt: Float = 0f,  // 0 .. 1

    // Detail & Clarity
    val sharpen: Float = 0f,         // 0.0 .. 2.0
    val clarity: Float = 0f,         // -1.0 .. +1.0
    val dehaze: Float = 0f,          // 0.0 .. 1.0
    val grain: Float = 0f,           // 0.0 .. 1.0
    val vignette: Float = 0f,        // 0.0 .. 1.0
    val chromaticAberration: Float = 0f, // 0.0 .. 1.0

    // 3D Spatial Relighting (GPU luminance-derived normal map)
    val lightEnabled: Boolean = true,
    val lightAzimuthDeg: Float = 38f,   // -180 .. +180
    val lightElevationDeg: Float = 48f, // 5 .. 85
    val lightIntensity: Float = 0.0f,   // 0.0 .. 1.5
    val lightSpecularity: Float = 0.25f,// 0.0 .. 1.0
    val reliefDepth: Float = 0.35f,     // 0.0 .. 1.5

    // Transform & Geometry
    val rotationDeg: Float = 0f,     // -180 .. +180
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val cropZoom: Float = 1f,        // 1.0 .. 3.0

    // Filter preset strength
    val monochromeMix: Float = 0f    // 0.0 .. 1.0
) {
    fun isNeutral(): Boolean = this == Neutral

    fun clamped(): AdjustmentState = copy(
        exposure = exposure.coerceIn(-2f, 2f),
        brightness = brightness.coerceIn(-1f, 1f),
        contrast = contrast.coerceIn(0.25f, 2f),
        highlights = highlights.coerceIn(-1f, 1f),
        shadows = shadows.coerceIn(-1f, 1f),
        whites = whites.coerceIn(-1f, 1f),
        blacks = blacks.coerceIn(-1f, 1f),
        gamma = gamma.coerceIn(0.4f, 2.2f),
        temperature = temperature.coerceIn(-1f, 1f),
        tint = tint.coerceIn(-1f, 1f),
        saturation = saturation.coerceIn(0f, 2f),
        vibrance = vibrance.coerceIn(-1f, 1f),
        hueShift = hueShift.coerceIn(-180f, 180f),
        splitShadowHue = ((splitShadowHue % 360f) + 360f) % 360f,
        splitShadowAmt = splitShadowAmt.coerceIn(0f, 1f),
        splitHighlightHue = ((splitHighlightHue % 360f) + 360f) % 360f,
        splitHighlightAmt = splitHighlightAmt.coerceIn(0f, 1f),
        sharpen = sharpen.coerceIn(0f, 2f),
        clarity = clarity.coerceIn(-1f, 1f),
        dehaze = dehaze.coerceIn(0f, 1f),
        grain = grain.coerceIn(0f, 1f),
        vignette = vignette.coerceIn(0f, 1f),
        chromaticAberration = chromaticAberration.coerceIn(0f, 1f),
        lightAzimuthDeg = lightAzimuthDeg.coerceIn(-180f, 180f),
        lightElevationDeg = lightElevationDeg.coerceIn(5f, 85f),
        lightIntensity = lightIntensity.coerceIn(0f, 1.5f),
        lightSpecularity = lightSpecularity.coerceIn(0f, 1f),
        reliefDepth = reliefDepth.coerceIn(0f, 1.5f),
        rotationDeg = rotationDeg.coerceIn(-180f, 180f),
        cropZoom = cropZoom.coerceIn(1f, 3f),
        monochromeMix = monochromeMix.coerceIn(0f, 1f)
    )

    companion object {
        val Neutral = AdjustmentState()
    }
}
