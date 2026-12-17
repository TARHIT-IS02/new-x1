package com.spatial.photostudio.core.math

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin 4x4 column-major matrix math library.
 * Independent of Android Framework so it runs cleanly in JVM unit tests.
 */
object Matrix3D {

    fun identity(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f,
        0f, 0f, 1f, 0f,
        0f, 0f, 0f, 1f
    )

    fun setIdentity(m: FloatArray) {
        for (i in 0 until 16) m[i] = 0f
        m[0] = 1f; m[5] = 1f; m[10] = 1f; m[15] = 1f
    }

    fun multiply(out: FloatArray, a: FloatArray, b: FloatArray) {
        val tmp = FloatArray(16)
        for (col in 0 until 4) {
            for (row in 0 until 4) {
                tmp[col * 4 + row] =
                    a[0 * 4 + row] * b[col * 4 + 0] +
                    a[1 * 4 + row] * b[col * 4 + 1] +
                    a[2 * 4 + row] * b[col * 4 + 2] +
                    a[3 * 4 + row] * b[col * 4 + 3]
            }
        }
        System.arraycopy(tmp, 0, out, 0, 16)
    }

    fun perspective(out: FloatArray, fovDeg: Float, aspect: Float, near: Float, far: Float) {
        val f = 1f / tan(Math.toRadians((fovDeg * 0.5f).toDouble())).toFloat()
        val nf = 1f / (near - far)
        for (i in 0 until 16) out[i] = 0f
        out[0] = f / aspect.coerceAtLeast(0.01f)
        out[5] = f
        out[10] = (far + near) * nf
        out[11] = -1f
        out[14] = (2f * far * near) * nf
    }

    fun ortho(out: FloatArray, left: Float, right: Float, bottom: Float, top: Float, near: Float, far: Float) {
        for (i in 0 until 16) out[i] = 0f
        out[0] = 2f / (right - left)
        out[5] = 2f / (top - bottom)
        out[10] = -2f / (far - near)
        out[12] = -(right + left) / (right - left)
        out[13] = -(top + bottom) / (top - bottom)
        out[14] = -(far + near) / (far - near)
        out[15] = 1f
    }

    fun translate(out: FloatArray, x: Float, y: Float, z: Float) {
        setIdentity(out)
        out[12] = x
        out[13] = y
        out[14] = z
    }

    fun rotateX(out: FloatArray, angleDeg: Float) {
        val r = Math.toRadians(angleDeg.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        setIdentity(out)
        out[5] = c
        out[6] = s
        out[9] = -s
        out[10] = c
    }

    fun rotateY(out: FloatArray, angleDeg: Float) {
        val r = Math.toRadians(angleDeg.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        setIdentity(out)
        out[0] = c
        out[2] = -s
        out[8] = s
        out[10] = c
    }

    /**
     * Converts spherical azimuth & elevation angles (degrees) to a normalized 3D light direction vector.
     */
    fun sphericalToDirection(azimuthDeg: Float, elevationDeg: Float): FloatArray {
        val az = Math.toRadians(azimuthDeg.toDouble())
        val el = Math.toRadians(elevationDeg.toDouble())
        val x = (cos(el) * sin(az)).toFloat()
        val y = sin(el).toFloat()
        val z = (cos(el) * cos(az)).toFloat()
        val len = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-5f)
        return floatArrayOf(x / len, y / len, z / len)
    }

    /**
     * Builds a camera view matrix orbiting the origin artboard with yaw, pitch, distance, and pan.
     */
    fun buildOrbitView(
        out: FloatArray,
        yawDeg: Float,
        pitchDeg: Float,
        distance: Float,
        panX: Float,
        panY: Float
    ) {
        val trans = FloatArray(16)
        val rx = FloatArray(16)
        val ry = FloatArray(16)
        val rot = FloatArray(16)

        translate(trans, -panX, -panY, -distance)
        rotateX(rx, pitchDeg)
        rotateY(ry, yawDeg)
        multiply(rot, rx, ry)
        multiply(out, trans, rot)
    }
}
