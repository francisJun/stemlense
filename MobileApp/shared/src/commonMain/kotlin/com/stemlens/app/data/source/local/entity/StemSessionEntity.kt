package com.stemlens.app.data.source.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.stemlens.app.domain.model.EducationalContent
import com.stemlens.app.domain.model.GeminiPrebuiltVoice
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemComponent
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.VoiceAccent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Entity(tableName = "stem_sessions")
data class StemSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "subject_name")
    val subjectName: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "confidence")
    val confidence: Float,
    @ColumnInfo(name = "uncertainty_note")
    val uncertaintyNote: String? = null,
    @ColumnInfo(name = "original_image_path")
    val originalImagePath: String,
    @ColumnInfo(name = "cutout_image_path")
    val cutoutImagePath: String? = null,
    @ColumnInfo(name = "has_segmentation_cutout")
    val hasSegmentationCutout: Boolean = false,
    @ColumnInfo(name = "persona_json")
    val personaJson: String,
    @ColumnInfo(name = "educational_content_json")
    val educationalContentJson: String,
    @ColumnInfo(name = "learner_level")
    val learnerLevel: String,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long,
    @ColumnInfo(name = "last_accessed_at_millis")
    val lastAccessedAtMillis: Long,
    @ColumnInfo(name = "best_quiz_score")
    val bestQuizScore: Int? = null,
    @ColumnInfo(name = "best_quiz_total")
    val bestQuizTotal: Int? = null,
)

@Serializable
private data class PersonaPayload(
    val characterName: String = "",
    val greeting: String = "",
    val speakingStyle: String = "",
    val personalityTraits: List<String> = emptyList(),
    val voiceName: String = GeminiPrebuiltVoice.PUCK.voiceName,
    val accentCode: String = VoiceAccent.GHANAIAN_ENGLISH.code,
    val voicePitch: Float = 1.0f,
    val voiceCadence: Float = 1.0f,
)

@Serializable
private data class ComponentPayload(
    val name: String = "",
    val role: String = "",
    val explanation: String = "",
    val funFact: String? = null,
)

@Serializable
private data class EducationalContentPayload(
    val overview: String = "",
    val purposeAndImportance: String = "",
    val howItWorks: String = "",
    val components: List<ComponentPayload> = emptyList(),
    val scientificFacts: List<String> = emptyList(),
    val analogies: List<String> = emptyList(),
    val keyConcepts: List<String> = emptyList(),
    val suggestedQuestions: List<String> = emptyList(),
)

private val localJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun StemSessionEntity.toModel(): StemSession {
    val personaPayload = runCatching { localJson.decodeFromString<PersonaPayload>(personaJson) }
        .getOrDefault(PersonaPayload())
    val contentPayload = runCatching {
        localJson.decodeFromString<EducationalContentPayload>(educationalContentJson)
    }.getOrDefault(EducationalContentPayload())

    return StemSession(
        id = id,
        subjectName = subjectName,
        category = StemCategory.fromWireName(category),
        confidence = confidence,
        uncertaintyNote = uncertaintyNote,
        originalImagePath = originalImagePath,
        cutoutImagePath = cutoutImagePath,
        hasSegmentationCutout = hasSegmentationCutout,
        persona = StemPersona(
            characterName = personaPayload.characterName,
            greeting = personaPayload.greeting,
            speakingStyle = personaPayload.speakingStyle,
            personalityTraits = personaPayload.personalityTraits,
            voiceName = personaPayload.voiceName,
            accentCode = personaPayload.accentCode,
            voicePitch = personaPayload.voicePitch,
            voiceCadence = personaPayload.voiceCadence,
        ),
        educationalContent = EducationalContent(
            overview = contentPayload.overview,
            purposeAndImportance = contentPayload.purposeAndImportance,
            howItWorks = contentPayload.howItWorks,
            components = contentPayload.components.map {
                StemComponent(
                    name = it.name,
                    role = it.role,
                    explanation = it.explanation,
                    funFact = it.funFact,
                )
            },
            scientificFacts = contentPayload.scientificFacts,
            analogies = contentPayload.analogies,
            keyConcepts = contentPayload.keyConcepts,
            suggestedQuestions = contentPayload.suggestedQuestions,
        ),
        learnerLevel = LearnerLevel.fromName(learnerLevel),
        createdAtMillis = createdAtMillis,
        lastAccessedAtMillis = lastAccessedAtMillis,
        bestQuizScore = bestQuizScore,
        bestQuizTotal = bestQuizTotal,
    )
}

fun StemSession.toEntity(): StemSessionEntity = StemSessionEntity(
    id = id,
    subjectName = subjectName,
    category = category.name,
    confidence = confidence,
    uncertaintyNote = uncertaintyNote,
    originalImagePath = originalImagePath,
    cutoutImagePath = cutoutImagePath,
    hasSegmentationCutout = hasSegmentationCutout,
    personaJson = localJson.encodeToString(
        PersonaPayload(
            characterName = persona.characterName,
            greeting = persona.greeting,
            speakingStyle = persona.speakingStyle,
            personalityTraits = persona.personalityTraits,
            voiceName = persona.voiceName,
            accentCode = persona.accentCode,
            voicePitch = persona.voicePitch,
            voiceCadence = persona.voiceCadence,
        ),
    ),
    educationalContentJson = localJson.encodeToString(
        EducationalContentPayload(
            overview = educationalContent.overview,
            purposeAndImportance = educationalContent.purposeAndImportance,
            howItWorks = educationalContent.howItWorks,
            components = educationalContent.components.map {
                ComponentPayload(
                    name = it.name,
                    role = it.role,
                    explanation = it.explanation,
                    funFact = it.funFact,
                )
            },
            scientificFacts = educationalContent.scientificFacts,
            analogies = educationalContent.analogies,
            keyConcepts = educationalContent.keyConcepts,
            suggestedQuestions = educationalContent.suggestedQuestions,
        ),
    ),
    learnerLevel = learnerLevel.name,
    createdAtMillis = createdAtMillis,
    lastAccessedAtMillis = lastAccessedAtMillis,
    bestQuizScore = bestQuizScore,
    bestQuizTotal = bestQuizTotal,
)
