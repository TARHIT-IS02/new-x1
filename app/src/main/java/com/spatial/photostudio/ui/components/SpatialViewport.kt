package com.spatial.photostudio.ui.components

import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.spatial.photostudio.core.model.AdjustmentState
import com.spatial.photostudio.core.model.SpatialCameraState
import com.spatial.photostudio.core.model.ViewportMode
import com.spatial.photostudio.engine.gpu.SpatialSceneRenderer

/**
 * Hardware-accelerated OpenGL ES 3.0 viewport hosting the 3D spatial artboard and 2D preview.
 * Supports single-finger orbit/split-wipe, two-finger pan, and pinch-to-zoom.
 */
@Composable
fun SpatialViewport(
    bitmap: Bitmap?,
    adjustments: AdjustmentState,
    cameraState: SpatialCameraState,
    onCameraTransform: ((SpatialCameraState) -> SpatialCameraState) -> Unit,
    onFpsUpdated: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { SpatialSceneRenderer(onFpsUpdated = onFpsUpdated) }

    val glView = remember {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(3)
            preserveEGLContextOnPause = true
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    LaunchedEffect(bitmap) {
        if (bitmap != null && !bitmap.isRecycled) {
            renderer.setImage(bitmap)
        }
    }
    LaunchedEffect(adjustments) {
        renderer.updateAdjustments(adjustments)
    }
    LaunchedEffect(cameraState) {
        renderer.updateCamera(cameraState)
    }

    DisposableEffect(Unit) {
        glView.onResume()
        onDispose {
            glView.onPause()
        }
    }

    val currentCameraMode = cameraState.mode

    AndroidView(
        factory = {
            var lastX = 0f
            var lastY = 0f
            var lastPointerCount = 0

            val scaleDetector = ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        val factor = detector.scaleFactor.coerceIn(0.8f, 1.25f)
                        onCameraTransform { cam ->
                            cam.copy(distance = (cam.distance / factor))
                        }
                        return true
                    }
                }
            )

            glView.setOnTouchListener { view, event ->
                scaleDetector.onTouchEvent(event)
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.x
                        lastY = event.y
                        lastPointerCount = 1
                    }
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        lastPointerCount = event.pointerCount
                        lastX = event.x
                        lastY = event.y
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = event.x - lastX
                        val dy = event.y - lastY
                        lastX = event.x
                        lastY = event.y

                        if (event.pointerCount >= 2 || lastPointerCount >= 2) {
                            // Two-finger pan
                            onCameraTransform { cam ->
                                cam.copy(
                                    panX = cam.panX - dx * 0.0045f,
                                    panY = cam.panY + dy * 0.0045f
                                )
                            }
                        } else {
                            when (currentCameraMode) {
                                ViewportMode.MODE_3D -> {
                                    onCameraTransform { cam ->
                                        cam.copy(
                                            yawDeg = cam.yawDeg + dx * 0.22f,
                                            pitchDeg = cam.pitchDeg + dy * 0.22f
                                        )
                                    }
                                }
                                ViewportMode.MODE_2D -> {
                                    onCameraTransform { cam ->
                                        cam.copy(
                                            panX = cam.panX - dx * 0.0045f,
                                            panY = cam.panY + dy * 0.0045f
                                        )
                                    }
                                }
                                ViewportMode.SPLIT_COMPARE -> {
                                    val w = view.width.coerceAtLeast(1)
                                    val normalized = (event.x / w.toFloat()).coerceIn(0.05f, 0.95f)
                                    onCameraTransform { cam -> cam.copy(splitPosition = normalized) }
                                }
                            }
                        }
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        lastPointerCount = 0
                        view.performClick()
                    }
                }
                true
            }
            glView
        },
        update = {
            renderer.updateAdjustments(adjustments)
            renderer.updateCamera(cameraState)
        },
        modifier = modifier
    )
}
