package com.spatial.photostudio.core.data

import android.content.Context
import android.content.SharedPreferences
import com.spatial.photostudio.core.model.AppSettings
import com.spatial.photostudio.core.model.EditorTool
import org.json.JSONArray

/**
 * Persists user-controlled tool visibility, ordering, and GPU viewport preferences.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val defaultOrder = EditorTool.defaultOrder.map { it.id }
        val savedOrder = parseStringList(prefs.getString(KEY_TOOL_ORDER, null))
            .ifEmpty { defaultOrder }
        val hiddenIds = parseStringList(prefs.getString(KEY_HIDDEN_TOOLS, null)).toSet()

        return AppSettings(
            toolOrderIds = savedOrder,
            hiddenToolIds = hiddenIds,
            prefer120Fps = prefs.getBoolean(KEY_PREFER_120FPS, true),
            showTelemetryHud = prefs.getBoolean(KEY_SHOW_HUD, true),
            showGridIn3D = prefs.getBoolean(KEY_SHOW_GRID, true),
            showArtboardFrame = prefs.getBoolean(KEY_SHOW_FRAME, true),
            gpuHighPrecision = prefs.getBoolean(KEY_GPU_HIGH_PREC, true),
            hapticFeedback = prefs.getBoolean(KEY_HAPTICS, true),
            autoResetCameraOn2D = prefs.getBoolean(KEY_AUTO_RESET_2D, true)
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_TOOL_ORDER, JSONArray(settings.toolOrderIds).toString())
            .putString(KEY_HIDDEN_TOOLS, JSONArray(settings.hiddenToolIds.toList()).toString())
            .putBoolean(KEY_PREFER_120FPS, settings.prefer120Fps)
            .putBoolean(KEY_SHOW_HUD, settings.showTelemetryHud)
            .putBoolean(KEY_SHOW_GRID, settings.showGridIn3D)
            .putBoolean(KEY_SHOW_FRAME, settings.showArtboardFrame)
            .putBoolean(KEY_GPU_HIGH_PREC, settings.gpuHighPrecision)
            .putBoolean(KEY_HAPTICS, settings.hapticFeedback)
            .putBoolean(KEY_AUTO_RESET_2D, settings.autoResetCameraOn2D)
            .apply()
    }

    fun resetDefaults(): AppSettings {
        val defaults = AppSettings()
        save(defaults)
        return defaults
    }

    private fun parseStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { index -> arr.optString(index) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "spatial_studio_settings"
        private const val KEY_TOOL_ORDER = "tool_order_ids"
        private const val KEY_HIDDEN_TOOLS = "hidden_tool_ids"
        private const val KEY_PREFER_120FPS = "prefer_120fps"
        private const val KEY_SHOW_HUD = "show_telemetry_hud"
        private const val KEY_SHOW_GRID = "show_grid_3d"
        private const val KEY_SHOW_FRAME = "show_artboard_frame"
        private const val KEY_GPU_HIGH_PREC = "gpu_high_precision"
        private const val KEY_HAPTICS = "haptic_feedback"
        private const val KEY_AUTO_RESET_2D = "auto_reset_2d"
    }
}
