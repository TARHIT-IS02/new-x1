package com.spatial.photostudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.core.model.EditorTool
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes

/**
 * Customizable bottom boxy tool dock honoring user's hide/unhide and order preferences.
 */
@Composable
fun ToolDockBar(
    tools: List<EditorTool>,
    activeTool: EditorTool,
    onToolSelected: (EditorTool) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioColors.PanelDark)
            .border(1.dp, StudioColors.Border)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tools.forEach { tool ->
            val selected = tool == activeTool
            Column(
                modifier = Modifier
                    .widthIn(min = 60.dp)
                    .background(
                        if (selected) StudioColors.PanelActive else StudioColors.PanelElevated,
                        StudioShapes.Small
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) StudioColors.Accent else StudioColors.Border,
                        shape = StudioShapes.Small
                    )
                    .clickable { onToolSelected(tool) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = SpatialIcons.forTool(tool),
                    contentDescription = tool.label,
                    tint = if (selected) StudioColors.Accent else StudioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = tool.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) StudioColors.TextPrimary else StudioColors.TextSecondary
                )
            }
        }
    }
}
