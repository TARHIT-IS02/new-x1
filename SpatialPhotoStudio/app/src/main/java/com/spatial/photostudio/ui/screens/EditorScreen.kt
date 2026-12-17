package com.spatial.photostudio.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spatial.photostudio.ui.components.AdjustmentInspector
import com.spatial.photostudio.ui.components.ExportDialog
import com.spatial.photostudio.ui.components.SpatialHudOverlay
import com.spatial.photostudio.ui.components.SpatialViewport
import com.spatial.photostudio.ui.components.ToolDockBar
import com.spatial.photostudio.ui.components.TopActionBar
import com.spatial.photostudio.ui.state.EditorViewModel
import com.spatial.photostudio.ui.theme.StudioColors
import com.spatial.photostudio.ui.theme.StudioShapes
import kotlinx.coroutines.delay

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importImage(uri)
        }
    }

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2600L)
            viewModel.clearStatusMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Background)
    ) {
        TopActionBar(
            viewportMode = state.camera.mode,
            canUndo = state.canUndo,
            canRedo = state.canRedo,
            hasImage = state.hasImage,
            onImportClick = { imagePicker.launch("image/*") },
            onModeSelected = viewModel::setViewportMode,
            onUndoClick = viewModel::undo,
            onRedoClick = viewModel::redo,
            onExportClick = { viewModel.setExportDialogVisible(true) },
            onSettingsClick = onOpenSettings
        )

        // Central GPU 3D / 2D Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(StudioColors.Background)
        ) {
            SpatialViewport(
                bitmap = state.sourceBitmap,
                adjustments = state.adjustments,
                cameraState = state.camera,
                onCameraTransform = viewModel::updateCamera,
                onFpsUpdated = viewModel::updateFps,
                modifier = Modifier.fillMaxSize()
            )

            if (state.settings.showTelemetryHud) {
                SpatialHudOverlay(
                    camera = state.camera,
                    fps = state.currentFps,
                    imageWidth = state.imageWidth,
                    imageHeight = state.imageHeight,
                    onResetCamera = viewModel::resetCamera,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // Minimalist empty state overlay when no photo is loaded
            if (!state.hasImage && !state.isImporting) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(StudioColors.PanelDark.copy(alpha = 0.92f), StudioShapes.Medium)
                        .border(1.dp, StudioColors.BorderStrong, StudioShapes.Medium)
                        .clickable { imagePicker.launch("image/*") }
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Import photo",
                        tint = StudioColors.Accent,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "IMPORT PHOTO",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioColors.TextPrimary
                    )
                    Text(
                        text = "PNG, JPEG, WebP, HEIC into 3D Space",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioColors.TextSecondary
                    )
                }
            }

            if (state.isImporting || state.isExporting) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(StudioColors.PanelDark.copy(alpha = 0.92f), StudioShapes.Small)
                        .border(1.dp, StudioColors.BorderStrong, StudioShapes.Small)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = StudioColors.Accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (state.isExporting) "Rendering Full-Res GPU Export" else "Decoding Image",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioColors.TextPrimary
                        )
                    }
                }
            }

            state.statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .background(StudioColors.PanelElevated.copy(alpha = 0.95f), StudioShapes.Small)
                        .border(1.dp, StudioColors.BorderStrong, StudioShapes.Small)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.TextPrimary
                    )
                }
            }
        }

        // Context-sensitive GPU tool controls
        AdjustmentInspector(
            activeTool = state.activeTool,
            adjustments = state.adjustments,
            camera = state.camera,
            enableHaptics = state.settings.hapticFeedback,
            onAdjustmentChange = viewModel::updateAdjustment,
            onCommitUndo = viewModel::commitUndoSnapshot,
            onCameraChange = viewModel::updateCamera,
            onApplyPreset = viewModel::applyPreset
        )

        // User-ordered & filtered bottom tool dock
        ToolDockBar(
            tools = state.settings.visibleTools(),
            activeTool = state.activeTool,
            onToolSelected = viewModel::selectTool
        )
    }

    if (state.showExportDialog) {
        ExportDialog(
            imageWidth = state.imageWidth,
            imageHeight = state.imageHeight,
            onDismiss = { viewModel.setExportDialogVisible(false) },
            onConfirmExport = viewModel::exportImage
        )
    }
}
