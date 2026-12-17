package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.spatial.photostudio.core.model.ExportConfig
import com.spatial.photostudio.core.model.ExportFormat
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes

@Composable
fun ExportDialog(
    imageWidth: Int,
    imageHeight: Int,
    onDismiss: () -> Unit,
    onConfirmExport: (ExportConfig) -> Unit
) {
    var selectedFormat by remember { mutableStateOf(ExportFormat.PNG) }
    var quality by remember { mutableIntStateOf(96) }
    var preserveOriginal by remember { mutableStateOf(true) }
    var scaleFactor by remember { mutableFloatStateOf(1.0f) }
    var filenamePrefix by remember { mutableStateOf("SPATIAL_EDIT") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioColors.PanelDark, StudioShapes.Medium)
                .border(1.dp, StudioColors.BorderStrong, StudioShapes.Medium)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "EXPORT IMAGE (GPU)",
                style = MaterialTheme.typography.titleMedium,
                color = StudioColors.TextPrimary
            )

            OutlinedTextField(
                value = filenamePrefix,
                onValueChange = { raw ->
                    filenamePrefix = raw.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(32)
                },
                label = { Text("Filename Prefix", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioColors.Accent,
                    unfocusedBorderColor = StudioColors.Border,
                    focusedTextColor = StudioColors.TextPrimary,
                    unfocusedTextColor = StudioColors.TextPrimary,
                    focusedLabelColor = StudioColors.Accent,
                    unfocusedLabelColor = StudioColors.TextSecondary,
                    cursorColor = StudioColors.Accent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "FORMAT",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExportFormat.entries.take(2).forEach { fmt ->
                        FormatChip(
                            label = fmt.label,
                            selected = fmt == selectedFormat,
                            onClick = { selectedFormat = fmt },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExportFormat.entries.drop(2).forEach { fmt ->
                        FormatChip(
                            label = fmt.label,
                            selected = fmt == selectedFormat,
                            onClick = { selectedFormat = fmt },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (selectedFormat.supportsQuality) {
                PrecisionSlider(
                    label = "Compression Quality",
                    value = quality.toFloat(),
                    valueRange = 60f..100f,
                    defaultValue = 96f,
                    onValueChange = { quality = it.toInt() },
                    formatValue = { "${it.toInt()}%" }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.PanelElevated, StudioShapes.Small)
                    .border(1.dp, StudioColors.Border, StudioShapes.Small)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Original Resolution",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "${(imageWidth * if (preserveOriginal) 1f else scaleFactor).toInt()} x ${(imageHeight * if (preserveOriginal) 1f else scaleFactor).toInt()} px",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Switch(
                    checked = preserveOriginal,
                    onCheckedChange = { preserveOriginal = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = StudioColors.Background,
                        checkedTrackColor = StudioColors.Accent,
                        uncheckedThumbColor = StudioColors.TextSecondary,
                        uncheckedTrackColor = StudioColors.PanelDark
                    )
                )
            }

            if (!preserveOriginal) {
                PrecisionSlider(
                    label = "Output Scale",
                    value = scaleFactor,
                    valueRange = 0.25f..1.0f,
                    defaultValue = 1.0f,
                    onValueChange = { scaleFactor = it },
                    formatValue = { "${(it * 100).toInt()}%" }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = StudioColors.TextSecondary)
                }
                Button(
                    onClick = {
                        onConfirmExport(
                            ExportConfig(
                                format = selectedFormat,
                                quality = quality,
                                scaleFactor = scaleFactor,
                                preserveOriginalResolution = preserveOriginal,
                                filenamePrefix = filenamePrefix.ifBlank { "SPATIAL_EDIT" }
                            )
                        )
                    },
                    shape = StudioShapes.Small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Accent,
                        contentColor = StudioColors.Background
                    )
                ) {
                    Text("Render & Save")
                }
            }
        }
    }
}

@Composable
private fun FormatChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                if (selected) StudioColors.PanelActive else StudioColors.PanelElevated,
                StudioShapes.Small
            )
            .border(
                width = 1.dp,
                color = if (selected) StudioColors.Accent else StudioColors.Border,
                shape = StudioShapes.Small
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) StudioColors.TextPrimary else StudioColors.TextSecondary
        )
    }
}
