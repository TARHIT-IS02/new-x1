package com.spatial.photostudio

import com.spatial.photostudio.core.math.Matrix3D
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.sqrt

class Matrix3DTest {

    @Test
    fun identityMultiplicationPreservesMatrix() {
        val a = FloatArray(16)
        val out = FloatArray(16)
        Matrix3D.translate(a, 1.5f, -2.0f, 3.25f)
        Matrix3D.multiply(out, Matrix3D.identity(), a)

        assertEquals(1.5f, out[12], 0.0001f)
        assertEquals(-2.0f, out[13], 0.0001f)
        assertEquals(3.25f, out[14], 0.0001f)
    }

    @Test
    fun sphericalDirectionIsUnitLength() {
        val dir = Matrix3D.sphericalToDirection(azimuthDeg = 42f, elevationDeg = 35f)
        val len = sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2])
        assertEquals(1.0f, len, 0.0001f)
    }

    @Test
    fun buildOrbitViewSetsTranslationDistance() {
        val view = FloatArray(16)
        Matrix3D.buildOrbitView(
            out = view,
            yawDeg = 0f,
            pitchDeg = 0f,
            distance = 3.5f,
            panX = 0f,
            panY = 0f
        )
        assertEquals(-3.5f, view[14], 0.0001f)
    }
}
