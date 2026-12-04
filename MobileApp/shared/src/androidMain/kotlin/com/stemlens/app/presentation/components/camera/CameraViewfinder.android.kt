package com.stemlens.app.presentation.components.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.Executors

@Composable
actual fun NativeCameraViewfinder(
    controller: CameraCaptureController,
    modifier: Modifier,
    onImageCaptured: (filePath: String) -> Unit,
    onCameraError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var boundCamera: Camera? = null

        providerFuture.addListener(
            {
                runCatching {
                    val cameraProvider = providerFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    cameraProvider.unbindAll()

                    val groupBuilder = UseCaseGroup.Builder()
                        .addUseCase(preview)
                        .addUseCase(imageCapture)
                    previewView.viewPort?.let { groupBuilder.setViewPort(it) }

                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        groupBuilder.build(),
                    )
                    boundCamera = camera
                    controller.onFlashToggled = { enabled ->
                        camera.cameraControl.enableTorch(enabled)
                    }
                    controller.onCaptureRequested = {
                        imageCapture.takePicture(
                            captureExecutor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val savedPath = processCapturedImageProxy(
                                        context = context,
                                        imageProxy = image,
                                    )
                                    mainExecutor.execute {
                                        if (savedPath != null) {
                                            onImageCaptured(savedPath)
                                        } else {
                                            onCameraError("Failed to process captured photo.")
                                        }
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    mainExecutor.execute {
                                        onCameraError(exception.message ?: "Failed to capture image.")
                                    }
                                }
                            },
                        )
                    }
                }.onFailure { err ->
                    onCameraError(err.message ?: "Unable to open camera preview.")
                }
            },
            mainExecutor,
        )

        onDispose {
            controller.onCaptureRequested = null
            controller.onFlashToggled = null
            boundCamera = null
            runCatching { providerFuture.get().unbindAll() }
            captureExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}

/**
 * Converts a CameraX [ImageProxy] into an upright, guide-box-cropped JPEG matching what the user
 * framed on screen:
 * 1. Applies CameraX's `cropRect` (from PreviewView's ViewPort) so framing matches the preview.
 * 2. Physically rotates pixels by `imageInfo.rotationDegrees` so portrait photos never rotate 90°.
 * 3. Crops to the centered square guide-box region (74% of shorter side = 68% reticle + ~8% margin).
 * 4. Downscales to max 1024px for fast AI analysis and ML Kit segmentation.
 */
private fun processCapturedImageProxy(
    context: Context,
    imageProxy: ImageProxy,
): String? = try {
    val buffer = imageProxy.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
    val viewportCrop = Rect(imageProxy.cropRect)

    val rawBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null

    // 1. Apply ViewPort crop in sensor coordinates
    val safeLeft = viewportCrop.left.coerceIn(0, rawBitmap.width - 1)
    val safeTop = viewportCrop.top.coerceIn(0, rawBitmap.height - 1)
    val safeWidth = viewportCrop.width().coerceIn(1, rawBitmap.width - safeLeft)
    val safeHeight = viewportCrop.height().coerceIn(1, rawBitmap.height - safeTop)

    val viewportBitmap = if (safeWidth > 16 && safeHeight > 16) {
        Bitmap.createBitmap(rawBitmap, safeLeft, safeTop, safeWidth, safeHeight)
    } else {
        rawBitmap
    }

    // 2. Rotate pixels physically upright
    val uprightBitmap = if (rotationDegrees != 0) {
        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        Bitmap.createBitmap(
            viewportBitmap,
            0,
            0,
            viewportBitmap.width,
            viewportBitmap.height,
            matrix,
            true,
        )
    } else {
        viewportBitmap
    }

    // 3. Crop to the centered guide-box square (68% reticle + ~8% edge margin = 74%)
    val minSide = minOf(uprightBitmap.width, uprightBitmap.height)
    val guideSize = (minSide * 0.74f).toInt().coerceIn(1, minSide)
    val cropX = ((uprightBitmap.width - guideSize) / 2).coerceAtLeast(0)
    val cropY = ((uprightBitmap.height - guideSize) / 2).coerceAtLeast(0)
    val guideBitmap = Bitmap.createBitmap(uprightBitmap, cropX, cropY, guideSize, guideSize)

    // 4. Downscale to max 1024px for snappy upload and low memory usage
    val finalBitmap = if (guideBitmap.width > 1024) {
        val scale = 1024f / guideBitmap.width.toFloat()
        Bitmap.createBitmap(
            guideBitmap,
            0,
            0,
            guideBitmap.width,
            guideBitmap.height,
            Matrix().apply { postScale(scale, scale) },
            true,
        )
    } else {
        guideBitmap
    }

    val outFile = File(context.filesDir, "stem_capture_${UUID.randomUUID()}.jpg")
    FileOutputStream(outFile).use { stream ->
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, stream)
    }
    outFile.absolutePath
} catch (_: Exception) {
    null
} finally {
    imageProxy.close()
}
