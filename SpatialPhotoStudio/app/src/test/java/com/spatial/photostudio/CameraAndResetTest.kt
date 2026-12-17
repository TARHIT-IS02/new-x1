package com.spatial.photostudio

import com.spatial.photostudio.core.model.AdjustmentState
import com.spatial.photostudio.core.model.CameraAnglePreset
import com.spatial.photostudio.core.model.EditorTool
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.core.model.ViewportMode
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraAndResetTest {

    @Test
    fun resetLightLeavesColorUntouched() {
        val state = AdjustmentState(
            exposure = 1.2f,
            contrast = 1.5f,
            saturation = 0.65f,
            temperature = 0.4f
        )
        val reset = state.resetForTool(EditorTool.LIGHT)
        assertEquals(0f, reset.exposure, 0.0001f)
        assertEquals(1f, reset.contrast, 0.0001f)
        assertEquals(0.65f, reset.saturation, 0.0001f)
        assertEquals(0.4f, reset.temperature, 0.0001f)
    }

    @Test
    fun cameraPresetSwitchesTo3DAndAppliesAngles() {
        val cam = SpatialCameraState.Flat2D.withPreset(CameraAnglePreset.ISO_34)
        assertEquals(ViewportMode.MODE_3D, cam.mode)
        assertEquals(CameraAnglePreset.ISO_34.yawDeg, cam.yawDeg, 0.0001f)
        assertEquals(CameraAnglePreset.ISO_34.pitchDeg, cam.pitchDeg, 0.0001f)
        assertEquals(0f, cam.panX, 0.0001f)
        assertEquals(0f, cam.panY, 0.0001f)
    }
}
