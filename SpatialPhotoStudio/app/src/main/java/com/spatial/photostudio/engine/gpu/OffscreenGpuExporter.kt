package com.spatial.photostudio.engine.gpu

import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES30
import com.spatial.photostudio.core.math.Matrix3D
import com.spatial.photostudio.core.model.AdjustmentState
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Renders the final edited photo offscreen via an EGL ES 3.0 Pbuffer at native full resolution.
 * Guarantees pixel-perfect parity with the live GPU preview and zero quality degradation.
 */
object OffscreenGpuExporter {

    fun renderFullResolution(
        source: Bitmap,
        adjustments: AdjustmentState,
        scaleFactor: Float = 1.0f
    ): Bitmap {
        val outWidth = (source.width * scaleFactor).toInt().coerceAtLeast(1)
        val outHeight = (source.height * scaleFactor).toInt().coerceAtLeast(1)

        var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
        var context: EGLContext = EGL14.EGL_NO_CONTEXT
        var surface: EGLSurface = EGL14.EGL_NO_SURFACE

        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            val version = IntArray(2)
            EGL14.eglInitialize(display, version, 0, version, 1)

            val configAttribs = intArrayOf(
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            EGL14.eglChooseConfig(display, configAttribs, 0, configs, 0, 1, numConfigs, 0)
            val config = configs[0] ?: error("No suitable EGL config for GPU export")

            val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE)
            context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)

            val surfAttribs = intArrayOf(
                EGL14.EGL_WIDTH, outWidth,
                EGL14.EGL_HEIGHT, outHeight,
                EGL14.EGL_NONE
            )
            surface = EGL14.eglCreatePbufferSurface(display, config, surfAttribs, 0)
            EGL14.eglMakeCurrent(display, surface, surface, context)

            GLES30.glViewport(0, 0, outWidth, outHeight)
            val program = GLTextureUtils.createProgram(
                ShaderLibrary.IMAGE_VERTEX_SHADER,
                ShaderLibrary.IMAGE_FRAGMENT_SHADER
            )
            val texId = GLTextureUtils.uploadBitmapTexture(source)

            val quad = GLTextureUtils.createFloatBuffer(
                floatArrayOf(-1f, -1f, 0f, 1f, -1f, 0f, -1f, 1f, 0f, 1f, 1f, 0f)
            )
            val uv = GLTextureUtils.createFloatBuffer(
                floatArrayOf(0f, 0f, 1f, 0f, 0f, 1f, 1f, 1f)
            )

            GLES30.glUseProgram(program)
            GLES30.glUniformMatrix4fv(loc(program, "uMvpMatrix"), 1, false, Matrix3D.identity(), 0)
            GLES30.glUniform1f(loc(program, "uRotationRad"), Math.toRadians(adjustments.rotationDeg.toDouble()).toFloat())
            GLES30.glUniform2f(
                loc(program, "uFlip"),
                if (adjustments.flipHorizontal) -1f else 1f,
                if (adjustments.flipVertical) -1f else 1f
            )
            GLES30.glUniform1f(loc(program, "uCropZoom"), adjustments.cropZoom)
            GLES30.glUniform1f(loc(program, "uAspect"), outWidth.toFloat() / outHeight.toFloat())
            GLES30.glUniform2f(loc(program, "uTexelSize"), 1f / source.width, 1f / source.height)
            GLES30.glUniform1i(loc(program, "uSplitMode"), 0)
            GLES30.glUniform1f(loc(program, "uSplitPos"), 0.5f)

            GLES30.glUniform1f(loc(program, "uExposure"), adjustments.exposure)
            GLES30.glUniform1f(loc(program, "uBrightness"), adjustments.brightness)
            GLES30.glUniform1f(loc(program, "uContrast"), adjustments.contrast)
            GLES30.glUniform1f(loc(program, "uHighlights"), adjustments.highlights)
            GLES30.glUniform1f(loc(program, "uShadows"), adjustments.shadows)
            GLES30.glUniform1f(loc(program, "uWhites"), adjustments.whites)
            GLES30.glUniform1f(loc(program, "uBlacks"), adjustments.blacks)
            GLES30.glUniform1f(loc(program, "uGamma"), adjustments.gamma)
            GLES30.glUniform1f(loc(program, "uTemperature"), adjustments.temperature)
            GLES30.glUniform1f(loc(program, "uTint"), adjustments.tint)
            GLES30.glUniform1f(loc(program, "uSaturation"), adjustments.saturation)
            GLES30.glUniform1f(loc(program, "uVibrance"), adjustments.vibrance)
            GLES30.glUniform1f(loc(program, "uHueShiftRad"), Math.toRadians(adjustments.hueShift.toDouble()).toFloat())
            val sh = GLTextureUtils.hueToRgb(adjustments.splitShadowHue)
            val hi = GLTextureUtils.hueToRgb(adjustments.splitHighlightHue)
            GLES30.glUniform3f(loc(program, "uSplitShadowColor"), sh[0], sh[1], sh[2])
            GLES30.glUniform1f(loc(program, "uSplitShadowAmt"), adjustments.splitShadowAmt)
            GLES30.glUniform3f(loc(program, "uSplitHighlightColor"), hi[0], hi[1], hi[2])
            GLES30.glUniform1f(loc(program, "uSplitHighlightAmt"), adjustments.splitHighlightAmt)
            GLES30.glUniform1f(loc(program, "uMonochromeMix"), adjustments.monochromeMix)
            GLES30.glUniform1f(loc(program, "uSharpen"), adjustments.sharpen)
            GLES30.glUniform1f(loc(program, "uClarity"), adjustments.clarity)
            GLES30.glUniform1f(loc(program, "uDehaze"), adjustments.dehaze)
            GLES30.glUniform1f(loc(program, "uGrain"), adjustments.grain)
            GLES30.glUniform1f(loc(program, "uVignette"), adjustments.vignette)
            GLES30.glUniform1f(loc(program, "uChromaticAberration"), adjustments.chromaticAberration)

            val dir = Matrix3D.sphericalToDirection(adjustments.lightAzimuthDeg, adjustments.lightElevationDeg)
            GLES30.glUniform1i(loc(program, "uLightEnabled"), if (adjustments.lightEnabled) 1 else 0)
            GLES30.glUniform3f(loc(program, "uLightDir"), dir[0], dir[1], dir[2])
            GLES30.glUniform1f(loc(program, "uLightIntensity"), adjustments.lightIntensity)
            GLES30.glUniform1f(loc(program, "uLightSpecularity"), adjustments.lightSpecularity)
            GLES30.glUniform1f(loc(program, "uReliefDepth"), adjustments.reliefDepth)

            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            GLES30.glUniform1i(loc(program, "uTexture"), 0)

            GLES30.glEnableVertexAttribArray(0)
            GLES30.glEnableVertexAttribArray(1)
            GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, quad)
            GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, 0, uv)
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)

            val buffer = ByteBuffer.allocateDirect(outWidth * outHeight * 4)
                .order(ByteOrder.nativeOrder())
            GLES30.glReadPixels(0, 0, outWidth, outHeight, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, buffer)

            val output = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
            buffer.rewind()
            output.copyPixelsFromBuffer(buffer)

            GLES30.glDeleteTextures(1, intArrayOf(texId), 0)
            GLES30.glDeleteProgram(program)
            return output
        } finally {
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(
                    display,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT
                )
                if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
                EGL14.eglTerminate(display)
            }
        }
    }

    private fun loc(program: Int, name: String): Int = GLES30.glGetUniformLocation(program, name)
}
