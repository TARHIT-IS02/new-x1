package com.spatial.photostudio.ui.state

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.spatial.photostudio.core.data.SettingsRepository
import com.spatial.photostudio.core.history.HistoryManager
import com.spatial.photostudio.core.model.AdjustmentState
import com.spatial.photostudio.core.model.AppSettings
import com.spatial.photostudio.core.model.ColorPreset
import com.spatial.photostudio.core.model.EditorTool
import com.spatial.photostudio.core.model.ExportConfig
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.core.model.ViewportMode
import com.spatial.photostudio.engine.gpu.OffscreenGpuExporter
import com.spatial.photostudio.engine.io.ImageIOManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EditorUiState(
    val sourceBitmap: Bitmap? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val hasImage: Boolean = false,
    val adjustments: AdjustmentState = AdjustmentState.Neutral,
    val camera: SpatialCameraState = SpatialCameraState.Default3D,
    val activeTool: EditorTool = EditorTool.LIGHT,
    val settings: AppSettings = AppSettings(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val currentFps: Int = 0,
    val isExporting: Boolean = false,
    val isImporting: Boolean = false,
    val showExportDialog: Boolean = false,
    val statusMessage: String? = null
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val history = HistoryManager<AdjustmentState>(maxEntries = 50)

    private val initialSettings = settingsRepo.load()
    private val _uiState = MutableStateFlow(
        EditorUiState(
            settings = initialSettings,
            activeTool = initialSettings.visibleTools().firstOrNull() ?: EditorTool.LIGHT,
            camera = SpatialCameraState.Default3D.copy(
                showGrid = initialSettings.showGridIn3D,
                showFrameBorder = initialSettings.showArtboardFrame
            )
        )
    )
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun importImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, statusMessage = null) }
            val result = ImageIOManager.loadBitmap(getApplication(), uri)
            result.onSuccess { bmp ->
                history.clear()
                _uiState.update {
                    it.copy(
                        sourceBitmap = bmp,
                        imageWidth = bmp.width,
                        imageHeight = bmp.height,
                        hasImage = true,
                        adjustments = AdjustmentState.Neutral,
                        canUndo = false,
                        canRedo = false,
                        isImporting = false,
                        statusMessage = "Loaded ${bmp.width} x ${bmp.height}"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        statusMessage = err.message ?: "Failed to load image"
                    )
                }
            }
        }
    }

    fun selectTool(tool: EditorTool) {
        _uiState.update { it.copy(activeTool = tool) }
    }

    fun setViewportMode(mode: ViewportMode) {
        _uiState.update { state ->
            val nextCam = when (mode) {
                ViewportMode.MODE_2D -> {
                    if (state.settings.autoResetCameraOn2D) {
                        SpatialCameraState.Flat2D.copy(
                            showFrameBorder = state.settings.showArtboardFrame
                        )
                    } else {
                        state.camera.copy(mode = ViewportMode.MODE_2D)
                    }
                }
                ViewportMode.MODE_3D -> state.camera.copy(
                    mode = ViewportMode.MODE_3D,
                    yawDeg = if (state.camera.mode != ViewportMode.MODE_3D) -14f else state.camera.yawDeg,
                    pitchDeg = if (state.camera.mode != ViewportMode.MODE_3D) 10f else state.camera.pitchDeg,
                    distance = if (state.camera.mode != ViewportMode.MODE_3D) 3.2f else state.camera.distance,
                    showGrid = state.settings.showGridIn3D,
                    showFrameBorder = state.settings.showArtboardFrame
                )
                ViewportMode.SPLIT_COMPARE -> state.camera.copy(
                    mode = ViewportMode.SPLIT_COMPARE,
                    yawDeg = 0f,
                    pitchDeg = 0f,
                    distance = 2.65f,
                    panX = 0f,
                    panY = 0f
                )
            }
            state.copy(camera = nextCam.clamped())
        }
    }

    fun updateCamera(transform: (SpatialCameraState) -> SpatialCameraState) {
        _uiState.update { it.copy(camera = transform(it.camera).clamped()) }
    }

    fun resetCamera() {
        _uiState.update { state ->
            val next = if (state.camera.mode == ViewportMode.MODE_3D) {
                SpatialCameraState.Default3D.copy(
                    showGrid = state.settings.showGridIn3D,
                    showFrameBorder = state.settings.showArtboardFrame
                )
            } else {
                SpatialCameraState.Flat2D.copy(
                    mode = state.camera.mode,
                    showFrameBorder = state.settings.showArtboardFrame
                )
            }
            state.copy(camera = next)
        }
    }

    fun updateAdjustment(recordUndo: Boolean = false, transform: (AdjustmentState) -> AdjustmentState) {
        _uiState.update { state ->
            if (recordUndo) {
                history.pushSnapshot(state.adjustments)
            }
            state.copy(
                adjustments = transform(state.adjustments).clamped(),
                canUndo = history.canUndo,
                canRedo = history.canRedo
            )
        }
    }

    fun commitUndoSnapshot(previousState: AdjustmentState) {
        history.pushSnapshot(previousState)
        _uiState.update { it.copy(canUndo = history.canUndo, canRedo = history.canRedo) }
    }

    fun applyPreset(preset: ColorPreset) {
        _uiState.update { state ->
            history.pushSnapshot(state.adjustments)
            state.copy(
                adjustments = preset.transform(state.adjustments).clamped(),
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                statusMessage = "Applied ${preset.name}"
            )
        }
    }

    fun resetAllAdjustments() {
        _uiState.update { state ->
            if (!state.adjustments.isNeutral()) {
                history.pushSnapshot(state.adjustments)
            }
            state.copy(
                adjustments = AdjustmentState.Neutral,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                statusMessage = "Reset all adjustments"
            )
        }
    }

    fun undo() {
        _uiState.update { state ->
            val prev = history.undo(state.adjustments) ?: return@update state
            state.copy(
                adjustments = prev,
                canUndo = history.canUndo,
                canRedo = history.canRedo
            )
        }
    }

    fun redo() {
        _uiState.update { state ->
            val next = history.redo(state.adjustments) ?: return@update state
            state.copy(
                adjustments = next,
                canUndo = history.canUndo,
                canRedo = history.canRedo
            )
        }
    }

    fun updateFps(fps: Int) {
        _uiState.update { it.copy(currentFps = fps) }
    }

    fun setExportDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showExportDialog = visible) }
    }

    fun exportImage(config: ExportConfig) {
        val source = _uiState.value.sourceBitmap ?: return
        val adj = _uiState.value.adjustments
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, showExportDialog = false) }
            val result = withContext(Dispatchers.Default) {
                runCatching {
                    val scale = if (config.preserveOriginalResolution) 1.0f else config.scaleFactor
                    val rendered = OffscreenGpuExporter.renderFullResolution(source, adj, scale)
                    val savedUri = ImageIOManager.saveBitmap(getApplication(), rendered, config).getOrThrow()
                    rendered.recycle()
                    savedUri
                }
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        statusMessage = "Exported ${config.format.label} to Pictures/SpatialPhotoStudio"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        statusMessage = err.message ?: "Export failed"
                    )
                }
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            settingsRepo.save(updated)
            val visible = updated.visibleTools()
            val nextActive = if (state.activeTool in visible) state.activeTool else (visible.firstOrNull() ?: state.activeTool)
            state.copy(
                settings = updated,
                activeTool = nextActive,
                camera = state.camera.copy(
                    showGrid = updated.showGridIn3D,
                    showFrameBorder = updated.showArtboardFrame
                )
            )
        }
    }

    fun moveTool(toolId: String, direction: Int) {
        updateSettings { s ->
            val list = s.orderedTools().map { it.id }.toMutableList()
            val idx = list.indexOf(toolId)
            val target = idx + direction
            if (idx in list.indices && target in list.indices) {
                val item = list.removeAt(idx)
                list.add(target, item)
            }
            s.copy(toolOrderIds = list)
        }
    }

    fun toggleToolVisibility(toolId: String) {
        updateSettings { s ->
            val hidden = s.hiddenToolIds.toMutableSet()
            if (toolId in hidden) {
                hidden.remove(toolId)
            } else {
                // Keep at least one tool visible
                if (s.orderedTools().size - hidden.size > 1) {
                    hidden.add(toolId)
                }
            }
            s.copy(hiddenToolIds = hidden)
        }
    }

    fun resetSettings() {
        val defaults = settingsRepo.resetDefaults()
        _uiState.update {
            it.copy(
                settings = defaults,
                activeTool = defaults.visibleTools().firstOrNull() ?: EditorTool.LIGHT,
                camera = it.camera.copy(
                    showGrid = defaults.showGridIn3D,
                    showFrameBorder = defaults.showArtboardFrame
                ),
                statusMessage = "Settings reset to defaults"
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
