package com.spatial.photostudio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Clean boxy architectural geometry (2dp–6dp corners).
 */
object StudioShapes {
    val Micro = RoundedCornerShape(2.dp)
    val Small = RoundedCornerShape(4.dp)
    val Medium = RoundedCornerShape(6.dp)
    val Large = RoundedCornerShape(8.dp)
}

val SpatialMaterialShapes = Shapes(
    extraSmall = StudioShapes.Micro,
    small = StudioShapes.Small,
    medium = StudioShapes.Medium,
    large = StudioShapes.Large,
    extraLarge = StudioShapes.Large
)
