@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package com.stemlens.app.data.repository

import com.stemlens.app.data.BackgroundExecutor
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.data.source.local.PreScannedStemCatalog
import com.stemlens.app.data.source.local.dao.ChatMessageDao
import com.stemlens.app.data.source.local.dao.QuizAttemptDao
import com.stemlens.app.data.source.local.dao.StemSessionDao
import com.stemlens.app.data.source.local.entity.toEntity
import com.stemlens.app.data.source.local.entity.toModel
import com.stemlens.app.data.source.segmentation.SegmentationResult
import com.stemlens.app.data.source.segmentation.SubjectSegmenter
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.SubjectIdentification
import com.stemlens.app.util.file.FileManager
import com.stemlens.app.util.file.mimeTypeForFileName
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

enum class AnalysisStage(val label: String) {
    PREPARING_IMAGE("Preparing image…"),
    SEGMENTING_AND_IDENTIFYING("Identifying your STEM subject…"),
    BUILDING_EXPERIENCE("Bringing your subject to life…"),
}

sealed interface ScanAnalysisOutcome {
    data class Success(val session: StemSession) : ScanAnalysisOutcome

    data class NeedsClarification(
        val identification: SubjectIdentification,
        val capturedImagePath: String,
    ) : ScanAnalysisOutcome

    data class NotRecognized(
        val reason: String,
        val capturedImagePath: String,
    ) : ScanAnalysisOutcome
}

/**
 * Orchestrates the end-to-end STEMLens scan pipeline:
 * 1. Copies the captured/picked image into internal storage for reliable offline caching.
 * 2. Runs on-device subject segmentation (ML Kit / Apple Vision) AND Gemini vision identification in parallel.
 * 3. Validates identification confidence before generating structured educational content + first-person persona.
 * 4. Persists the complete [StemSession] and initial character greeting into Room 3.
 */
class StemSessionRepository(
    private val stemSessionDao: StemSessionDao,
    private val chatMessageDao: ChatMessageDao,
    private val quizAttemptDao: QuizAttemptDao,
    private val stemAiService: StemAiService,
    private val subjectSegmenter: SubjectSegmenter,
    private val fileManager: FileManager,
    private val chatRepository: StemChatRepository,
    private val backgroundExecutor: BackgroundExecutor = BackgroundExecutor.IO,
) {
    fun observeAllSessions(): Flow<List<StemSession>> = stemSessionDao.observeAll().map { entities -> entities.map { it.toModel() } }

    fun observeSession(sessionId: String): Flow<StemSession?> = stemSessionDao.observeById(sessionId).map { it?.toModel() }

    suspend fun getSessionById(sessionId: String): StemSession? = stemSessionDao.getById(sessionId)?.toModel()

    suspend fun markSessionAccessed(sessionId: String) {
        stemSessionDao.updateLastAccessed(
            id = sessionId,
            timestampMillis = Clock.System.now().toEpochMilliseconds(),
        )
    }

    /**
     * Opens one of the 6 bundled pre-scanned STEM subjects.
     * Seeds it into Room 3 + saves its character greeting on first open so chats & quiz scores
     * persist locally while keeping History clean until the learner actually explores it.
     */
    suspend fun openPreScannedSubject(
        presetId: String,
        learnerLevel: LearnerLevel,
    ): Result<String> = backgroundExecutor.execute {
        val now = Clock.System.now().toEpochMilliseconds()
        val existing = stemSessionDao.getById(presetId)
        if (existing != null) {
            stemSessionDao.updateLastAccessed(presetId, now)
            return@execute Result.success(presetId)
        }
        val preset = PreScannedStemCatalog.findById(presetId)
            ?: return@execute Result.failure(IllegalArgumentException("Unknown preset subject: $presetId"))
        val session = preset.toSession(learnerLevel = learnerLevel, nowMillis = now)
        stemSessionDao.upsert(session.toEntity())
        chatRepository.saveGreetingIfEmpty(session)
        Result.success(session.id)
    }

    suspend fun analyzeCapturedImage(
        sourceImagePath: String,
        learnerLevel: LearnerLevel,
        optionalUserHint: String? = null,
        acceptLowConfidence: Boolean = false,
        onStageChanged: (AnalysisStage) -> Unit = {},
    ): Result<ScanAnalysisOutcome> = backgroundExecutor.execute {
        onStageChanged(AnalysisStage.PREPARING_IMAGE)

        val extension = sourceImagePath.substringAfterLast('.', "jpg").lowercase()
        val internalFileName = fileManager.createNewUniqueFileNameWithExtension(extension)
        val copiedRelativeName = fileManager.copyFileToInternalDirectory(
            originalFileAbsolutePath = sourceImagePath,
            newFileName = internalFileName,
        ).getOrThrow()
        val internalOriginalPath = fileManager.getAbsoluteFilePathRelativeToInternal(copiedRelativeName)
        val imageBytes = fileManager.readInternalFileBytes(copiedRelativeName)
        val mimeType = mimeTypeForFileName(copiedRelativeName)

        val cutoutFileName = "CUTOUT_${Uuid.random()}.png"
        val cutoutOutputPath = fileManager.getAbsoluteFilePathRelativeToInternal(cutoutFileName)

        onStageChanged(AnalysisStage.SEGMENTING_AND_IDENTIFYING)

        val (segmentationResult, combinedResult) = coroutineScope {
            val segDeferred = async {
                withTimeoutOrNull(4_500L) {
                    subjectSegmenter.segmentSubject(
                        sourceImagePath = internalOriginalPath,
                        outputCutoutPath = cutoutOutputPath,
                    )
                } ?: SegmentationResult(
                    succeeded = false,
                    failureReason = "Segmentation timed out; using 2.5D lens view.",
                )
            }
            val aiDeferred = async {
                stemAiService.analyzeImageAndBuildProfile(
                    imageBytes = imageBytes,
                    mimeType = mimeType,
                    learnerLevel = learnerLevel,
                    optionalUserHint = optionalUserHint,
                    forceIncludeProfile = acceptLowConfidence,
                )
            }
            segDeferred.await() to aiDeferred.await()
        }

        val combined = combinedResult.getOrThrow()
        val identification = combined.identification

        if (!identification.isStemSubject || identification.subjectName.isBlank()) {
            return@execute Result.success(
                ScanAnalysisOutcome.NotRecognized(
                    reason = identification.uncertaintyNote
                        ?: "No clear STEM subject was found in this photo. Try pointing closer to an object, textbook diagram, or scientific tool in good lighting.",
                    capturedImagePath = internalOriginalPath,
                ),
            )
        }

        if (!identification.isReliable && !acceptLowConfidence) {
            return@execute Result.success(
                ScanAnalysisOutcome.NeedsClarification(
                    identification = identification,
                    capturedImagePath = internalOriginalPath,
                ),
            )
        }

        val (persona, content) = if (combined.persona != null && combined.educationalContent != null) {
            combined.persona to combined.educationalContent
        } else {
            onStageChanged(AnalysisStage.BUILDING_EXPERIENCE)
            stemAiService.generateEducationalProfile(
                identification = identification,
                learnerLevel = learnerLevel,
            ).getOrThrow()
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val session = StemSession(
            id = Uuid.random().toString(),
            subjectName = identification.subjectName,
            category = identification.category,
            confidence = identification.confidence,
            uncertaintyNote = identification.uncertaintyNote,
            originalImagePath = internalOriginalPath,
            cutoutImagePath = segmentationResult.cutoutFilePath,
            hasSegmentationCutout = segmentationResult.succeeded && segmentationResult.cutoutFilePath != null,
            persona = persona,
            educationalContent = content,
            learnerLevel = learnerLevel,
            createdAtMillis = now,
            lastAccessedAtMillis = now,
        )

        stemSessionDao.upsert(session.toEntity())
        chatRepository.saveGreetingIfEmpty(session)

        Result.success(ScanAnalysisOutcome.Success(session))
    }

    suspend fun deleteSession(sessionId: String) = backgroundExecutor.execute {
        chatMessageDao.deleteForSession(sessionId)
        quizAttemptDao.deleteForSession(sessionId)
        stemSessionDao.deleteById(sessionId)
        Result.success(Unit)
    }

    suspend fun clearAllHistory() = backgroundExecutor.execute {
        chatMessageDao.deleteAll()
        quizAttemptDao.deleteAll()
        stemSessionDao.deleteAll()
        Result.success(Unit)
    }
}
