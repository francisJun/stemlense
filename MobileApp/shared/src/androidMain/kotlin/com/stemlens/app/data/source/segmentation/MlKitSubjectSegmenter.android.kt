package com.stemlens.app.data.source.segmentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import com.stemlens.app.util.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume

/**
 * On-device subject segmentation using Google ML Kit Subject Segmentation.
 * Extracts the salient foreground subject, trims transparent margins, and writes a crisp PNG cutout
 * for the floating 2.5D AR stage.
 */
class MlKitSubjectSegmenter : SubjectSegmenter {

    private val client by lazy {
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundBitmap()
            .build()
        SubjectSegmentation.getClient(options)
    }

    override suspend fun segmentSubject(
        sourceImagePath: String,
        outputCutoutPath: String,
    ): SegmentationResult = withContext(Dispatchers.Default) {
        try {
            val sourceFile = File(sourceImagePath)
            if (!sourceFile.exists()) {
                return@withContext SegmentationResult(
                    succeeded = false,
                    failureReason = "Source image not found at $sourceImagePath",
                )
            }

            val bitmap = decodeScaledBitmap(sourceFile, maxDimension = 640)
                ?: return@withContext SegmentationResult(
                    succeeded = false,
                    failureReason = "Unable to decode source bitmap.",
                )

            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val foregroundBitmap = suspendCancellableCoroutine<Bitmap?> { continuation ->
                client.process(inputImage)
                    .addOnSuccessListener { result ->
                        if (continuation.isActive) {
                            continuation.resume(result.foregroundBitmap)
                        }
                    }
                    .addOnFailureListener { error ->
                        AppLogger.e("ML Kit subject segmentation failed: ${error.message}", error)
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
            }

            if (foregroundBitmap == null) {
                return@withContext SegmentationResult(
                    succeeded = false,
                    failureReason = "No foreground subject isolated.",
                )
            }

            val trimmed = trimTransparentMargins(foregroundBitmap)
                ?: return@withContext SegmentationResult(
                    succeeded = false,
                    failureReason = "Segmented cutout was empty.",
                )

            val outFile = File(outputCutoutPath)
            outFile.parentFile?.mkdirs()
            FileOutputStream(outFile).use { stream ->
                trimmed.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }

            SegmentationResult(
                cutoutFilePath = outFile.absolutePath,
                succeeded = true,
            )
        } catch (e: Exception) {
            AppLogger.e("Subject segmentation error: ${e.message}", e)
            SegmentationResult(
                succeeded = false,
                failureReason = e.message,
            )
        }
    }

    private fun decodeScaledBitmap(file: File, maxDimension: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
    }

    private fun trimTransparentMargins(bitmap: Bitmap): Bitmap? {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1
        var opaqueCount = 0

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                if (Color.alpha(pixels[rowOffset + x]) > 24) {
                    opaqueCount++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        // Reject near-empty masks (<1% of frame) so the UI uses the clean 2.5D card fallback
        if (maxX < minX || maxY < minY || opaqueCount < (width * height * 0.01f)) {
            return null
        }

        val pad = 8
        val cropLeft = (minX - pad).coerceAtLeast(0)
        val cropTop = (minY - pad).coerceAtLeast(0)
        val cropRight = (maxX + pad).coerceAtMost(width - 1)
        val cropBottom = (maxY + pad).coerceAtMost(height - 1)

        return Bitmap.createBitmap(
            bitmap,
            cropLeft,
            cropTop,
            (cropRight - cropLeft + 1).coerceAtLeast(1),
            (cropBottom - cropTop + 1).coerceAtLeast(1),
        )
    }
}
