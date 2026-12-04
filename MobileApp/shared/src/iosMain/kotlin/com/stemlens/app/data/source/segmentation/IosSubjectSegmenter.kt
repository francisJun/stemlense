package com.stemlens.app.data.source.segmentation

import com.stemlens.app.util.IosVisionSegmenterBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * iOS subject segmentation backed by Apple Vision Framework (`VNGenerateForegroundInstanceMaskRequest`)
 * via [IosVisionSegmenterBridge].
 */
class IosSubjectSegmenter(
    private val bridge: IosVisionSegmenterBridge,
) : SubjectSegmenter {

    override suspend fun segmentSubject(
        sourceImagePath: String,
        outputCutoutPath: String,
    ): SegmentationResult = suspendCancellableCoroutine { continuation ->
        bridge.segmentSubject(sourceImagePath, outputCutoutPath) { succeeded, failureReason ->
            if (!continuation.isActive) return@segmentSubject
            continuation.resume(
                SegmentationResult(
                    cutoutFilePath = if (succeeded) outputCutoutPath else null,
                    succeeded = succeeded,
                    failureReason = failureReason,
                ),
            )
        }
    }
}
