package com.spatial.photostudio

import com.spatial.photostudio.core.model.AdjustmentState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdjustmentStateTest {

    @Test
    fun neutralStateReportsNeutral() {
        assertTrue(AdjustmentState.Neutral.isNeutral())
    }

    @Test
    fun modifiedStateIsNotNeutral() {
        val modified = AdjustmentState.Neutral.copy(exposure = 0.5f)
        assertFalse(modified.isNeutral())
    }

    @Test
    fun clampedEnforcesSafeParameterRanges() {
        val extreme = AdjustmentState(
            exposure = 99f,
            contrast = -5f,
            saturation = 10f,
            hueShift = 500f,
            splitShadowHue = -30f,
            cropZoom = 0.2f,
            lightElevationDeg = 200f
        ).clamped()

        assertEquals(2f, extreme.exposure, 0.0001f)
        assertEquals(0.25f, extreme.contrast, 0.0001f)
        assertEquals(2f, extreme.saturation, 0.0001f)
        assertEquals(180f, extreme.hueShift, 0.0001f)
        assertEquals(330f, extreme.splitShadowHue, 0.0001f)
        assertEquals(1f, extreme.cropZoom, 0.0001f)
        assertEquals(85f, extreme.lightElevationDeg, 0.0001f)
    }
}
