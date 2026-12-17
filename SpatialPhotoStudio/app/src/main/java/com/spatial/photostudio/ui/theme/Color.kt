package com.spatial.photostudio.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Minimalist dark gray & dark light-gray studio palette.
 * Strictly neutral, zero neon colors, high legibility for accurate color grading.
 */
object StudioColors {
    val Background = Color(0xFF111214)       // Deep charcoal canvas backdrop
    val PanelDark = Color(0xFF17191C)        // Primary toolbar & inspector background
    val PanelElevated = Color(0xFF1F2227)    // Boxy control cards & raised surfaces
    val PanelActive = Color(0xFF2B2F36)      // Selected tool / active chip fill
    val Border = Color(0xFF2E333B)           // Crisp 1dp hairline border
    val BorderStrong = Color(0xFF424852)     // Focused/active hairline border

    val TextPrimary = Color(0xFFE6E8EC)      // Crisp neutral off-white
    val TextSecondary = Color(0xFF9AA1AC)    // Muted light gray labels
    val TextTertiary = Color(0xFF686F7A)     // Numeric units & disabled labels

    val Accent = Color(0xFFD4D8DF)           // Neutral platinum slider & active indicator
    val AccentMuted = Color(0xFF7D8591)      // Inactive track / secondary stroke
    val DangerMuted = Color(0xFFB36B6B)      // Restrained muted rose for errors/reset
    val SuccessMuted = Color(0xFF7CA388)     // Restrained muted sage for export confirmation
}
