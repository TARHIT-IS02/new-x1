package com.spatial.photostudio.engine.gpu

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.os.SystemClock
import android.util.Log
import com.spatial.photostudio.core.math.Matrix3D
import com.spatial.photostudio.core.model.AdjustmentState
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.core.model.ViewportMode
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * OpenGL ES 3.0 renderer powering both 2D pixel-accurate preview and the 3D spatial artboard.
 * Includes a 3D light direction rig indicator, Z-depth planes, and crash-safe shader init.
 */
class SpatialSceneRenderer(
    private val onFpsUpdated: (Int) -> Unit = {}
) : GLSurfaceView.Renderer {

    private val pendingBitmap = AtomicReference<Bitmap?>(null)
    @Volatile private var adjustments: AdjustmentState = AdjustmentState.Neutral
    @Volatile private var cameraState: SpatialCameraState = SpatialCameraState.Default3D

    private var imageProgram = 0
    private var lineProgram = 0
    private var imageTextureId = 0
    private var imageWidth = 1
    private var imageHeight = 1
    private var viewportWidth = 1
    private var viewportHeight = 1

    private var quadVertexBuffer: FloatBuffer? = null
    private var quadUvBuffer: FloatBuffer? = null
    private var gridVertexBuffer: FloatBuffer? = null
    private var gridVertexCount = 0

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var frameCount = 0
    private var lastFpsSampleMs = SystemClock.elapsedRealtime()
    private var initFailed = false

    fun setImage(bitmap: Bitmap) {
        pendingBitmap.set(bitmap)
    }

    fun updateAdjustments(state: AdjustmentState) {
        adjustments = state
    }

    fun updateCamera(state: SpatialCameraState) {
        cameraState = state
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.067f, 0.071f, 0.078f, 1.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        try {
            imageProgram = GLTextureUtils.createProgram(
                ShaderLibrary.IMAGE_VERTEX_SHADER,
                ShaderLibrary.IMAGE_FRAGMENT_SHADER
            )
            lineProgram = GLTextureUtils.createProgram(
                ShaderLibrary.LINE_VERTEX_SHADER,
                ShaderLibrary.LINE_FRAGMENT_SHADER
            )
            buildGridGeometry()
            rebuildArtboardQuad(1.6f, 1.0f)
            initFailed = false
        } catch (t: Throwable) {
            initFailed = true
            Log.e(TAG, "GL shader initialization failed", t)
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES30.glViewport(0, 0, viewportWidth, viewportHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (initFailed) return

        val nextBmp = pendingBitmap.getAndSet(null)
        if (nextBmp != null && !nextBmp.isRecycled) {
            imageTextureId = GLTextureUtils.uploadBitmapTexture(nextBmp, imageTextureId)
            imageWidth = nextBmp.width.coerceAtLeast(1)
            imageHeight = nextBmp.height.coerceAtLeast(1)
            val aspect = imageWidth.toFloat() / imageHeight.toFloat()
            val halfW = if (aspect >= 1f) 1.0f else aspect
            val halfH = if (aspect >= 1f) 1f / aspect else 1.0f
            rebuildArtboardQuad(halfW, halfH)
        }

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        val cam = cameraState
        val viewAspect = viewportWidth.toFloat() / viewportHeight.toFloat()

        if (cam.mode == ViewportMode.MODE_2D || cam.mode == ViewportMode.SPLIT_COMPARE) {
            val orthoScale = (cam.distance / 2.65f).coerceIn(0.45f, 3.0f)
            Matrix3D.ortho(
                projectionMatrix,
                -viewAspect * orthoScale, viewAspect * orthoScale,
                -orthoScale, orthoScale,
                -5f, 5f
            )
            Matrix3D.translate(viewMatrix, -cam.panX * 0.5f, -cam.panY * 0.5f, 0f)
            Matrix3D.setIdentity(modelMatrix)
        } else {
            Matrix3D.perspective(projectionMatrix, cam.fovDeg, viewAspect, 0.1f, 30f)
            Matrix3D.buildOrbitView(
                viewMatrix,
                cam.yawDeg,
                cam.pitchDeg,
                cam.distance,
                cam.panX,
                cam.panY
            )
            Matrix3D.translate(modelMatrix, 0f, cam.artboardElevation, 0f)
        }

        if (cam.mode == ViewportMode.MODE_3D && cam.showGrid) {
            drawSpatialGrid()
        }

        if (cam.mode == ViewportMode.MODE_3D && cam.showDepthLayers && imageTextureId != 0) {
            drawDepthPlanes(cam)
        }

        if (imageTextureId != 0) {
            drawArtboard(cam)
            if (cam.showFrameBorder) {
                drawArtboardBorder(cam)
            }
            if (cam.mode == ViewportMode.MODE_3D && cam.showLightRigGuide &&
                adjustments.lightEnabled && adjustments.lightIntensity > 0.01f
            ) {
                drawLightRigVector(cam)
            }
        }

        sampleFps()
    }

    private fun drawArtboard(cam: SpatialCameraState) {
        val adj = adjustments
        Matrix3D.multiply(mvMatrix, viewMatrix, modelMatrix)
        Matrix3D.multiply(mvpMatrix, projectionMatrix, mvMatrix)

        GLES30.glUseProgram(imageProgram)
        GLES30.glUniformMatrix4fv(loc(imageProgram, "uMvpMatrix"), 1, false, mvpMatrix, 0)
        GLES30.glUniform1f(loc(imageProgram, "uRotationRad"), Math.toRadians(adj.rotationDeg.toDouble()).toFloat())
        GLES30.glUniform2f(
            loc(imageProgram, "uFlip"),
            if (adj.flipHorizontal) -1f else 1f,
            if (adj.flipVertical) -1f else 1f
        )
        GLES30.glUniform1f(loc(imageProgram, "uCropZoom"), adj.cropZoom)
        GLES30.glUniform1f(loc(imageProgram, "uAspect"), imageWidth.toFloat() / imageHeight.toFloat())
        GLES30.glUniform2f(loc(imageProgram, "uTexelSize"), 1f / imageWidth, 1f / imageHeight)

        val splitActive = if (cam.mode == ViewportMode.SPLIT_COMPARE) 1 else 0
        GLES30.glUniform1i(loc(imageProgram, "uSplitMode"), splitActive)
        GLES30.glUniform1f(loc(imageProgram, "uSplitPos"), cam.splitPosition)

        GLES30.glUniform1f(loc(imageProgram, "uExposure"), adj.exposure)
        GLES30.glUniform1f(loc(imageProgram, "uBrightness"), adj.brightness)
        GLES30.glUniform1f(loc(imageProgram, "uContrast"), adj.contrast)
        GLES30.glUniform1f(loc(imageProgram, "uHighlights"), adj.highlights)
        GLES30.glUniform1f(loc(imageProgram, "uShadows"), adj.shadows)
        GLES30.glUniform1f(loc(imageProgram, "uWhites"), adj.whites)
        GLES30.glUniform1f(loc(imageProgram, "uBlacks"), adj.blacks)
        GLES30.glUniform1f(loc(imageProgram, "uGamma"), adj.gamma)

        GLES30.glUniform1f(loc(imageProgram, "uTemperature"), adj.temperature)
        GLES30.glUniform1f(loc(imageProgram, "uTint"), adj.tint)
        GLES30.glUniform1f(loc(imageProgram, "uSaturation"), adj.saturation)
        GLES30.glUniform1f(loc(imageProgram, "uVibrance"), adj.vibrance)
        GLES30.glUniform1f(loc(imageProgram, "uHueShiftRad"), Math.toRadians(adj.hueShift.toDouble()).toFloat())
        val shRgb = GLTextureUtils.hueToRgb(adj.splitShadowHue)
        val hiRgb = GLTextureUtils.hueToRgb(adj.splitHighlightHue)
        GLES30.glUniform3f(loc(imageProgram, "uSplitShadowColor"), shRgb[0], shRgb[1], shRgb[2])
        GLES30.glUniform1f(loc(imageProgram, "uSplitShadowAmt"), adj.splitShadowAmt)
        GLES30.glUniform3f(loc(imageProgram, "uSplitHighlightColor"), hiRgb[0], hiRgb[1], hiRgb[2])
        GLES30.glUniform1f(loc(imageProgram, "uSplitHighlightAmt"), adj.splitHighlightAmt)
        GLES30.glUniform1f(loc(imageProgram, "uMonochromeMix"), adj.monochromeMix)

        GLES30.glUniform1f(loc(imageProgram, "uSharpen"), adj.sharpen)
        GLES30.glUniform1f(loc(imageProgram, "uClarity"), adj.clarity)
        GLES30.glUniform1f(loc(imageProgram, "uDehaze"), adj.dehaze)
        GLES30.glUniform1f(loc(imageProgram, "uGrain"), adj.grain)
        GLES30.glUniform1f(loc(imageProgram, "uVignette"), adj.vignette)
        GLES30.glUniform1f(loc(imageProgram, "uChromaticAberration"), adj.chromaticAberration)

        val dir = Matrix3D.sphericalToDirection(adj.lightAzimuthDeg, adj.lightElevationDeg)
        GLES30.glUniform1i(loc(imageProgram, "uLightEnabled"), if (adj.lightEnabled) 1 else 0)
        GLES30.glUniform3f(loc(imageProgram, "uLightDir"), dir[0], dir[1], dir[2])
        GLES30.glUniform1f(loc(imageProgram, "uLightIntensity"), adj.lightIntensity)
        GLES30.glUniform1f(loc(imageProgram, "uLightSpecularity"), adj.lightSpecularity)
        GLES30.glUniform1f(loc(imageProgram, "uReliefDepth"), adj.reliefDepth)

        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, imageTextureId)
        GLES30.glUniform1i(loc(imageProgram, "uTexture"), 0)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, quadVertexBuffer)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, 0, quadUvBuffer)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
    }

    private fun drawLightRigVector(cam: SpatialCameraState) {
        val dir = Matrix3D.sphericalToDirection(
            adjustments.lightAzimuthDeg,
            adjustments.lightElevationDeg
        )
        val armLen = 1.15f
        val rigModel = FloatArray(16)
        Matrix3D.translate(rigModel, 0f, cam.artboardElevation, 0.02f)
        Matrix3D.multiply(mvMatrix, viewMatrix, rigModel)
        Matrix3D.multiply(mvpMatrix, projectionMatrix, mvMatrix)

        val lineBuf = GLTextureUtils.createFloatBuffer(
            floatArrayOf(
                0f, 0f, 0f,
                dir[0] * armLen, dir[1] * armLen, dir[2] * armLen
            )
        )
        GLES30.glUseProgram(lineProgram)
        GLES30.glUniformMatrix4fv(loc(lineProgram, "uMvpMatrix"), 1, false, mvpMatrix, 0)
        GLES30.glUniform4f(loc(lineProgram, "uColor"), 0.84f, 0.86f, 0.90f, 0.78f)
        GLES30.glLineWidth(2.4f)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, lineBuf)
        GLES30.glDrawArrays(GLES30.GL_LINES, 0, 2)
        GLES30.glDisableVertexAttribArray(0)
    }

    private fun drawSpatialGrid() {
        val gridModel = FloatArray(16)
        Matrix3D.translate(gridModel, 0f, -0.85f, 0f)
        Matrix3D.multiply(mvMatrix, viewMatrix, gridModel)
        Matrix3D.multiply(mvpMatrix, projectionMatrix, mvMatrix)

        GLES30.glUseProgram(lineProgram)
        GLES30.glUniformMatrix4fv(loc(lineProgram, "uMvpMatrix"), 1, false, mvpMatrix, 0)
        GLES30.glUniform4f(loc(lineProgram, "uColor"), 0.24f, 0.26f, 0.29f, 0.55f)
        GLES30.glLineWidth(1.0f)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, gridVertexBuffer)
        GLES30.glDrawArrays(GLES30.GL_LINES, 0, gridVertexCount)
        GLES30.glDisableVertexAttribArray(0)
    }

    private fun drawDepthPlanes(cam: SpatialCameraState) {
        val aspect = imageWidth.toFloat() / imageHeight.toFloat()
        val hw = if (aspect >= 1f) 1.0f else aspect
        val hh = if (aspect >= 1f) 1f / aspect else 1.0f
        val planeOffsets = floatArrayOf(-cam.layerSpacing * 2f, -cam.layerSpacing)

        GLES30.glUseProgram(lineProgram)
        GLES30.glLineWidth(1.2f)
        GLES30.glEnableVertexAttribArray(0)

        for ((idx, zOff) in planeOffsets.withIndex()) {
            val layerModel = FloatArray(16)
            Matrix3D.translate(layerModel, 0f, cam.artboardElevation, zOff)
            Matrix3D.multiply(mvMatrix, viewMatrix, layerModel)
            Matrix3D.multiply(mvpMatrix, projectionMatrix, mvMatrix)

            val pad = 0.04f + idx * 0.03f
            val border = GLTextureUtils.createFloatBuffer(
                floatArrayOf(
                    -hw - pad, -hh - pad, 0f,
                     hw + pad, -hh - pad, 0f,
                     hw + pad,  hh + pad, 0f,
                    -hw - pad,  hh + pad, 0f
                )
            )
            GLES30.glUniformMatrix4fv(loc(lineProgram, "uMvpMatrix"), 1, false, mvpMatrix, 0)
            val alpha = 0.16f + idx * 0.14f
            GLES30.glUniform4f(loc(lineProgram, "uColor"), 0.56f, 0.59f, 0.64f, alpha)
            GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, border)
            GLES30.glDrawArrays(GLES30.GL_LINE_LOOP, 0, 4)
        }
        GLES30.glDisableVertexAttribArray(0)
    }

    private fun drawArtboardBorder(cam: SpatialCameraState) {
        val aspect = imageWidth.toFloat() / imageHeight.toFloat()
        val hw = if (aspect >= 1f) 1.005f else aspect + 0.005f
        val hh = if (aspect >= 1f) (1f / aspect) + 0.005f else 1.005f

        val borderModel = FloatArray(16)
        if (cam.mode == ViewportMode.MODE_3D) {
            Matrix3D.translate(borderModel, 0f, cam.artboardElevation, 0.004f)
        } else {
            Matrix3D.translate(borderModel, 0f, 0f, 0.004f)
        }
        Matrix3D.multiply(mvMatrix, viewMatrix, borderModel)
        Matrix3D.multiply(mvpMatrix, projectionMatrix, mvMatrix)

        val border = GLTextureUtils.createFloatBuffer(
            floatArrayOf(
                -hw, -hh, 0f,
                 hw, -hh, 0f,
                 hw,  hh, 0f,
                -hw,  hh, 0f
            )
        )
        GLES30.glUseProgram(lineProgram)
        GLES30.glLineWidth(2.0f)
        GLES30.glUniformMatrix4fv(loc(lineProgram, "uMvpMatrix"), 1, false, mvpMatrix, 0)
        GLES30.glUniform4f(loc(lineProgram, "uColor"), 0.50f, 0.53f, 0.58f, 0.72f)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, border)
        GLES30.glDrawArrays(GLES30.GL_LINE_LOOP, 0, 4)
        GLES30.glDisableVertexAttribArray(0)
    }

    private fun rebuildArtboardQuad(halfW: Float, halfH: Float) {
        quadVertexBuffer = GLTextureUtils.createFloatBuffer(
            floatArrayOf(
                -halfW, -halfH, 0f,
                 halfW, -halfH, 0f,
                -halfW,  halfH, 0f,
                 halfW,  halfH, 0f
            )
        )
        quadUvBuffer = GLTextureUtils.createFloatBuffer(
            floatArrayOf(
                0f, 1f,
                1f, 1f,
                0f, 0f,
                1f, 0f
            )
        )
    }

    private fun buildGridGeometry() {
        val size = 4.0f
        val divisions = 16
        val step = (size * 2f) / divisions
        val coords = ArrayList<Float>()
        for (i in 0..divisions) {
            val pos = -size + i * step
            coords.add(pos); coords.add(0f); coords.add(-size)
            coords.add(pos); coords.add(0f); coords.add(size)
            coords.add(-size); coords.add(0f); coords.add(pos)
            coords.add(size); coords.add(0f); coords.add(pos)
        }
        gridVertexCount = coords.size / 3
        gridVertexBuffer = GLTextureUtils.createFloatBuffer(coords.toFloatArray())
    }

    private fun sampleFps() {
        frameCount++
        val now = SystemClock.elapsedRealtime()
        val elapsed = now - lastFpsSampleMs
        if (elapsed >= 600L) {
            val fps = ((frameCount * 1000L) / elapsed).toInt()
            frameCount = 0
            lastFpsSampleMs = now
            onFpsUpdated(fps)
        }
    }

    private fun loc(program: Int, name: String): Int = GLES30.glGetUniformLocation(program, name)

    companion object {
        private const val TAG = "SpatialSceneRenderer"
    }
}
