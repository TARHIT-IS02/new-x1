package com.spatial.photostudio.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.CropRotate
import androidx.compose.material.icons.outlined.Deblur
import androidx.compose.material.icons.outlined.FilterBAndW
import androidx.compose.material.icons.outlined.Gradient
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import com.spatial.photostudio.core.model.EditorTool

/**
 * Vector icon mapping for every editing tool. Strictly vector icons, zero emojis.
 */
object SpatialIcons {
    fun forTool(tool: EditorTool): ImageVector = when (tool) {
        EditorTool.LIGHT -> Icons.Outlined.LightMode
        EditorTool.COLOR -> Icons.Outlined.Palette
        EditorTool.SPLIT_TONE -> Icons.Outlined.Gradient
        EditorTool.DETAIL -> Icons.Outlined.Deblur
        EditorTool.OPTICS -> Icons.Outlined.Camera
        EditorTool.RELIGHT_3D -> Icons.Outlined.AutoAwesome
        EditorTool.TRANSFORM -> Icons.Outlined.CropRotate
        EditorTool.LAYERS_3D -> Icons.Outlined.Layers
        EditorTool.PRESETS -> Icons.Outlined.FilterBAndW
    }

    val Fallback: ImageVector = Icons.Outlined.Tune
}
