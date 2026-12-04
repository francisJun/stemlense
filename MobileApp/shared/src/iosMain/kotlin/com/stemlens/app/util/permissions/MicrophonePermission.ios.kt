package com.stemlens.app.util.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted

@Composable
actual fun rememberMicrophonePermissionState(
    onResult: (granted: Boolean) -> Unit,
): MicrophonePermissionState = remember {
    object : MicrophonePermissionState {
        override val isGranted: Boolean
            get() = AVAudioSession.sharedInstance().recordPermission() ==
                AVAudioSessionRecordPermissionGranted

        override fun request() {
            AVAudioSession.sharedInstance().requestRecordPermission { allowed ->
                onResult(allowed)
            }
        }
    }
}
