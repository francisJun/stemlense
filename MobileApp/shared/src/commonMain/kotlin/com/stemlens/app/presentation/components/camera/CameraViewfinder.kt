package com.stemlens.app.presentation.components.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Controller exposed by the native camera viewfinder so shared Compose UI can trigger
 * photo capture and toggle the torch/flash without platform-specific screen code.
 */
class CameraCaptureController {
    internal var onCaptureRequested: (() -> Unit)? = null
    internal var onFlashToggled: ((Boolean) -> Unit)? = null

    fun capturePhoto() {
        onCaptureRequested?.invoke()
    }

    fun setFlashEnabled(enabled: Boolean) {
        onFlashToggled?.invoke(enabled)
    }
}

/**
 * Platform-native live camera preview:
 * - Android: CameraX `PreviewView` + `ImageCapture`
 * - iOS: AVFoundation `AVCaptureSession` + `AVCapturePhotoOutput` via `NativeViewFactory`
 */
@Composable
expect fun NativeCameraViewfinder(
    controller: CameraCaptureController,
    modifier: Modifier = Modifier,
    onImageCaptured: (filePath: String) -> Unit,
    onCameraError: (String) -> Unit,
)
