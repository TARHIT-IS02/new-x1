package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes
import java.util.Locale
import kotlin.math.abs

/**
 * Minimalist boxy precision slider with tabular numeric readout and one-tap reset.
 */
@Composable
fun PrecisionSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    defaultValue: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit = {},
    enableHaptics: Boolean = true,
    formatValue: (Float) -> String = { String.format(Locale.US, "%.2f", it) },
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val isModified = abs(value - defaultValue) > 0.004f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioColors.PanelElevated, StudioShapes.Small)
            .border(1.dp, StudioColors.Border, StudioShapes.Small)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(Locale.US),
                style = MaterialTheme.typography.labelMedium,
                color = if (isModified) StudioColors.TextPrimary else StudioColors.TextSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = formatValue(value),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isModified) StudioColors.Accent else StudioColors.TextTertiary
                )
                if (isModified) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.dp, StudioColors.BorderStrong, StudioShapes.Micro)
                            .clickable {
                                if (enableHaptics) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onValueChange(defaultValue)
                                onValueChangeFinished()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = "Reset $label",
                            tint = StudioColors.TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = { next ->
                val snapped = if (abs(next - defaultValue) < (valueRange.endInclusive - valueRange.start) * 0.015f) {
                    defaultValue
                } else {
                    next
                }
                onValueChange(snapped)
            },
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = StudioColors.Accent,
                activeTrackColor = StudioColors.Accent,
                inactiveTrackColor = StudioColors.BorderStrong
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
        )
    }
}
