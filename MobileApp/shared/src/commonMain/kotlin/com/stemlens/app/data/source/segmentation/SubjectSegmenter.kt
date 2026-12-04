package com.stemlens.app.data.source.segmentation

data class SegmentationResult(
    val cutoutFilePath: String? = null,
    val succeeded: Boolean = false,
    val failureReason: String? = null,
)

/**
 * On-device foreground subject segmentation contract.
 *
 * - Android: Google ML Kit Subject Segmentation (`play-services-mlkit-subject-segmentation`)
 * - iOS: Apple Vision Framework (`VNGenerateForegroundInstanceMaskRequest`)
 *
 * Always returns a graceful [SegmentationResult] rather than crashing when segmentation
 * is unavailable or finds no salient subject.
 */
interface SubjectSegmenter {
    suspend fun segmentSubject(
        sourceImagePath: String,
        outputCutoutPath: String,
    ): SegmentationResult
}
