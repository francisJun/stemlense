package com.stemlens.app.presentation.components.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitViewController
import com.stemlens.app.util.LocalNativeViewFactory

@Composable
actual fun NativeCameraViewfinder(
    controller: CameraCaptureController,
    modifier: Modifier,
    onImageCaptured: (filePath: String) -> Unit,
    onCameraError: (String) -> Unit,
) {
    val factory = LocalNativeViewFactory.current
    UIKitViewController(
        factory = {
            factory.createCameraPreviewView(
                onBindActions = { capture, setFlash ->
                    controller.onCaptureRequested = capture
                    controller.onFlashToggled = setFlash
                },
                onImageCaptured = onImageCaptured,
                onCameraError = onCameraError,
            )
        },
        modifier = modifier,
    )
}
