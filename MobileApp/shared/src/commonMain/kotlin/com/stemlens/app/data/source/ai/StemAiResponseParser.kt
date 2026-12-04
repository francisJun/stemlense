package com.stemlens.app.data.source.ai

import com.stemlens.app.domain.model.EducationalContent
import com.stemlens.app.domain.model.GeminiPrebuiltVoice
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemComponent
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.SubjectIdentification
import com.stemlens.app.domain.model.VoiceAccent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Pure, deterministic parser for structured JSON responses returned by Gemini / Firebase AI Logic.
 * Strips accidental markdown code fences and validates bounds so malformed AI outputs never crash the UI.
 */
object StemAiResponseParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun parseCombinedAnalysis(raw: String): Result<CombinedScanAnalysis> = runCatching {
        val cleaned = extractJsonObject(raw)
        val dto = json.decodeFromString<CombinedAnalysisDto>(cleaned)
        val idDto = dto.identification
        val identification = SubjectIdentification(
            isStemSubject = idDto.isStemSubject,
            confidence = idDto.confidence.coerceIn(0f, 1f),
            subjectName = idDto.subjectName.trim(),
            category = StemCategory.fromWireName(idDto.category),
            shortDescription = idDto.shortDescription.trim(),
            uncertaintyNote = idDto.uncertaintyNote?.trim()?.takeIf { it.isNotBlank() },
            alternativeCandidates = idDto.alternativeCandidates.map { it.trim() }.filter { it.isNotBlank() },
        )
        val persona = dto.persona?.let { p ->
            buildPersona(p, identification.subjectName)
        }
        val content = dto.educationalContent?.let { c ->
            EducationalContent(
                overview = c.overview.trim(),
                purposeAndImportance = c.purposeAndImportance.trim(),
                howItWorks = c.howItWorks.trim(),
                components = c.components
                    .filter { it.name.isNotBlank() && it.explanation.isNotBlank() }
                    .map {
                        StemComponent(
                            name = it.name.trim(),
                            role = it.role.trim(),
                            explanation = it.explanation.trim(),
                            funFact = it.funFact?.trim()?.takeIf { f -> f.isNotBlank() },
                        )
                    },
                scientificFacts = c.scientificFacts.map { it.trim() }.filter { it.isNotBlank() },
                analogies = c.analogies.map { it.trim() }.filter { it.isNotBlank() },
                keyConcepts = c.keyConcepts.map { it.trim() }.filter { it.isNotBlank() },
                suggestedQuestions = c.suggestedQuestions
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .ifEmpty {
                        listOf(
                            "What exactly do you do?",
                            "How do you work step by step?",
                            "Why are you important in science?",
                        )
                    },
            )
        }
        CombinedScanAnalysis(
            identification = identification,
            persona = persona,
            educationalContent = content,
        )
    }

    fun parseIdentification(raw: String): Result<SubjectIdentification> = runCatching {
        val cleaned = extractJsonObject(raw)
        val dto = json.decodeFromString<IdentificationDto>(cleaned)
        SubjectIdentification(
            isStemSubject = dto.isStemSubject,
            confidence = dto.confidence.coerceIn(0f, 1f),
            subjectName = dto.subjectName.trim(),
            category = StemCategory.fromWireName(dto.category),
            shortDescription = dto.shortDescription.trim(),
            uncertaintyNote = dto.uncertaintyNote?.trim()?.takeIf { it.isNotBlank() },
            alternativeCandidates = dto.alternativeCandidates.map { it.trim() }.filter { it.isNotBlank() },
        )
    }

    fun parseEducationalProfile(
        raw: String,
        fallbackSubjectName: String,
    ): Result<Pair<StemPersona, EducationalContent>> = runCatching {
        val cleaned = extractJsonObject(raw)
        val dto = json.decodeFromString<EducationalProfileDto>(cleaned)
        val persona = buildPersona(dto.persona, fallbackSubjectName)
        val content = EducationalContent(
            overview = dto.educationalContent.overview.trim(),
            purposeAndImportance = dto.educationalContent.purposeAndImportance.trim(),
            howItWorks = dto.educationalContent.howItWorks.trim(),
            components = dto.educationalContent.components
                .filter { it.name.isNotBlank() && it.explanation.isNotBlank() }
                .map {
                    StemComponent(
                        name = it.name.trim(),
                        role = it.role.trim(),
                        explanation = it.explanation.trim(),
                        funFact = it.funFact?.trim()?.takeIf { fact -> fact.isNotBlank() },
                    )
                },
            scientificFacts = dto.educationalContent.scientificFacts.map { it.trim() }.filter { it.isNotBlank() },
            analogies = dto.educationalContent.analogies.map { it.trim() }.filter { it.isNotBlank() },
            keyConcepts = dto.educationalContent.keyConcepts.map { it.trim() }.filter { it.isNotBlank() },
            suggestedQuestions = dto.educationalContent.suggestedQuestions
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty {
                    listOf(
                        "What exactly do you do?",
                        "How do you work step by step?",
                        "Why are you important in science?",
                    )
                },
        )
        persona to content
    }

    fun parseQuiz(raw: String): Result<List<QuizQuestion>> = runCatching {
        val cleaned = extractJsonObject(raw)
        val dto = json.decodeFromString<QuizResponseDto>(cleaned)
        val questions = dto.questions.mapIndexedNotNull { index, q ->
            val options = q.options.map { it.trim() }.filter { it.isNotBlank() }
            if (q.question.isBlank() || options.size < 2) return@mapIndexedNotNull null
            QuizQuestion(
                id = "q_${index + 1}",
                question = q.question.trim(),
                options = options,
                correctOptionIndex = q.correctOptionIndex.coerceIn(0, options.lastIndex),
                explanation = q.explanation.trim(),
                conceptTag = q.conceptTag.trim().ifBlank { "Core Concept" },
            )
        }
        require(questions.isNotEmpty()) { "No valid quiz questions were returned." }
        questions
    }

    internal fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) {
            trimmed.substring(start, end + 1)
        } else {
            trimmed
        }
    }

    @Serializable
    private data class CombinedAnalysisDto(
        val identification: IdentificationDto = IdentificationDto(),
        val persona: PersonaDto? = null,
        val educationalContent: EducationalContentDto? = null,
    )

    @Serializable
    private data class IdentificationDto(
        val isStemSubject: Boolean = false,
        val confidence: Float = 0f,
        val subjectName: String = "",
        val category: String = "GENERAL_SCIENCE",
        val shortDescription: String = "",
        val uncertaintyNote: String? = null,
        val alternativeCandidates: List<String> = emptyList(),
    )

    private fun buildPersona(dto: PersonaDto, subjectName: String): StemPersona {
        val voice = GeminiPrebuiltVoice.fromName(dto.voiceName)
            ?: GeminiPrebuiltVoice.pickForSubject(subjectName)
        val accent = if (dto.accentCode.isNullOrBlank()) {
            VoiceAccent.pickForSubject(subjectName)
        } else {
            VoiceAccent.fromCode(dto.accentCode)
        }
        return StemPersona(
            characterName = dto.characterName.trim().ifBlank { subjectName },
            greeting = dto.greeting.trim().ifBlank {
                "Hi! I'm $subjectName. Ask me anything about how I work!"
            },
            speakingStyle = dto.speakingStyle.trim().ifBlank { voice.vocalArchetype },
            personalityTraits = dto.personalityTraits.map { it.trim() }.filter { it.isNotBlank() },
            voiceName = voice.voiceName,
            accentCode = accent.code,
            voicePitch = voice.fallbackPitch,
            voiceCadence = voice.fallbackCadence,
        )
    }

    @Serializable
    private data class PersonaDto(
        val characterName: String = "",
        val greeting: String = "",
        val speakingStyle: String = "",
        val personalityTraits: List<String> = emptyList(),
        val voiceName: String? = null,
        val accentCode: String? = null,
    )

    @Serializable
    private data class ComponentDto(
        val name: String = "",
        val role: String = "",
        val explanation: String = "",
        val funFact: String? = null,
    )

    @Serializable
    private data class EducationalContentDto(
        val overview: String = "",
        val purposeAndImportance: String = "",
        val howItWorks: String = "",
        val components: List<ComponentDto> = emptyList(),
        val scientificFacts: List<String> = emptyList(),
        val analogies: List<String> = emptyList(),
        val keyConcepts: List<String> = emptyList(),
        val suggestedQuestions: List<String> = emptyList(),
    )

    @Serializable
    private data class EducationalProfileDto(
        val persona: PersonaDto = PersonaDto(),
        val educationalContent: EducationalContentDto = EducationalContentDto(),
    )

    @Serializable
    private data class QuizQuestionDto(
        val question: String = "",
        val options: List<String> = emptyList(),
        val correctOptionIndex: Int = 0,
        val explanation: String = "",
        val conceptTag: String = "",
    )

    @Serializable
    private data class QuizResponseDto(
        val questions: List<QuizQuestionDto> = emptyList(),
    )
}
