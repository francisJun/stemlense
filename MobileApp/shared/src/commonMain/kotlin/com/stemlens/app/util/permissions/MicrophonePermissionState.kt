package com.stemlens.app.util.permissions

import androidx.compose.runtime.Composable

/**
 * Lightweight microphone permission state for optional voice input (STT).
 * Learners can always use text input without granting microphone access.
 */
interface MicrophonePermissionState {
    val isGranted: Boolean
    fun request()
}

@Composable
expect fun rememberMicrophonePermissionState(
    onResult: (granted: Boolean) -> Unit = {},
): MicrophonePermissionState
