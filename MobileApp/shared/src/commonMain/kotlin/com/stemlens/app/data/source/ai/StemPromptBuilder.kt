package com.stemlens.app.data.source.ai

import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.ChatSender
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.SubjectIdentification

/**
 * Shared prompt templates that enforce STEMLens's 3-stage educational reliability architecture:
 * 1. Honest vision identification with explicit confidence & ambiguity.
 * 2. Factual educational extraction separated from persona framing.
 * 3. Grounded first-person character vs. general AI tutor conversation.
 */
object StemPromptBuilder {

    /**
     * Single-pass structured prompt that keeps identification, factual educational content,
     * and first-person persona strictly separated in JSON while cutting network latency in half.
     */
    fun buildCombinedAnalysisPrompt(
        learnerLevel: LearnerLevel,
        optionalUserHint: String? = null,
        forceIncludeProfile: Boolean = false,
    ): String = buildString {
        appendLine("STEMLens vision & curriculum engine. Return ONE compact JSON object (no markdown fences).")
        appendLine("Level: ${learnerLevel.displayName}. Accuracy overrides persona; never fabricate components ([] if none).")
        if (forceIncludeProfile) {
            appendLine("Force mode ON: populate persona & educationalContent for best STEM match; note uncertainty in uncertaintyNote.")
        } else {
            appendLine("Populate persona & educationalContent ONLY if isStemSubject=true and confidence>=0.6; else null.")
        }
        if (!optionalUserHint.isNullOrBlank()) {
            appendLine("Learner hint (verify vs image): \"$optionalUserHint\".")
        }
        appendLine("Keep each text field concise (1-2 sentences, max 4 components, 3 facts, 1 analogy, 3 concepts, 4 questions).")
        appendLine("Persona voice: choose distinct voiceName from [Puck,Kore,Fenrir,Aoede,Zephyr,Charon,Leda,Orus] and accentCode from [en-GH,en-GB,en-US,en-NG,en-KE,en-IN,en-AU] matching the character's vibe. Write the greeting in lively, natural spoken prose (never use bracketed tags like [excited] or [thought]).")
        appendLine(
            """{"identification":{"isStemSubject":true,"confidence":0.9,"subjectName":"","category":"BIOLOGY|PHYSICS|CHEMISTRY|MATHEMATICS|ENGINEERING|GENERAL_SCIENCE","shortDescription":"","uncertaintyNote":null,"alternativeCandidates":[]},"persona":{"characterName":"","greeting":"","speakingStyle":"","personalityTraits":["energetic","curious"],"voiceName":"Puck","accentCode":"en-GH"},"educationalContent":{"overview":"","purposeAndImportance":"","howItWorks":"","components":[{"name":"","role":"","explanation":"","funFact":null}],"scientificFacts":[],"analogies":[],"keyConcepts":[],"suggestedQuestions":[]}}""",
        )
    }

    fun buildIdentificationPrompt(optionalUserHint: String? = null): String = buildString {
        appendLine("You are the vision identification engine for STEMLens, an educational STEM learning assistant.")
        appendLine("Analyze the provided image carefully and identify the primary educational STEM subject.")
        appendLine("Valid STEM subjects include biological organisms, anatomical diagrams, scientific equipment, chemical structures/molecules, physical objects, engineering components, mathematical/geometric diagrams, and textbook illustrations.")
        appendLine()
        appendLine("STRICT ACCURACY RULES:")
        appendLine("- Never guess wildly. If the image is blurry, dark, ambiguous, or has no recognizable STEM subject, set isStemSubject=false or set confidence below 0.5 and explain why in uncertaintyNote.")
        appendLine("- If multiple subjects appear, identify the primary central subject and list other notable candidates in alternativeCandidates.")
        if (!optionalUserHint.isNullOrBlank()) {
            appendLine("- The learner provided this hint about what they scanned: \"$optionalUserHint\". Verify it against the image; do not blindly accept it if it contradicts the image.")
        }
        appendLine()
        appendLine("Respond ONLY with valid JSON matching this exact schema (no markdown fences):")
        appendLine(
            """
            {
              "isStemSubject": true,
              "confidence": 0.92,
              "subjectName": "Human Heart",
              "category": "BIOLOGY | PHYSICS | CHEMISTRY | MATHEMATICS | ENGINEERING | GENERAL_SCIENCE",
              "shortDescription": "One concise sentence describing what is visible.",
              "uncertaintyNote": null,
              "alternativeCandidates": []
            }
            """.trimIndent(),
        )
    }

    fun buildEducationalProfilePrompt(
        identification: SubjectIdentification,
        learnerLevel: LearnerLevel,
    ): String = buildString {
        appendLine("You are the educational curriculum engine for STEMLens.")
        appendLine("Generate accurate, well-structured educational content AND a friendly first-person educational persona for:")
        appendLine("- Subject: ${identification.subjectName}")
        appendLine("- Category: ${identification.category.displayName}")
        appendLine("- Visual context: ${identification.shortDescription}")
        appendLine("- Target learner level: ${learnerLevel.displayName} — ${learnerLevel.promptGuidance}")
        appendLine()
        appendLine("STRICT EDUCATIONAL RELIABILITY RULES:")
        appendLine("1. Scientific accuracy ALWAYS takes priority over personality or humor.")
        appendLine("2. Never fabricate specifications, measurements, or fake sub-components.")
        appendLine("3. Populate `components` ONLY if the subject genuinely has distinct, scientifically recognized parts (e.g., heart chambers, microscope lenses, battery terminals, atoms/bonds). Otherwise return an empty array [].")
        appendLine("4. Keep `scientificFacts` strictly factual and place simplified comparisons in `analogies` so learners can distinguish fact from analogy.")
        appendLine("5. The persona speaks in the first person (\"I am...\"), introduces its real scientific purpose warmly in 2-3 sentences, and stays educational.")
        appendLine("6. Provide 4–5 engaging, natural starter questions a curious student would ask.")
        appendLine()
        appendLine("Respond ONLY with valid JSON matching this exact schema (no markdown fences):")
        appendLine(
            """
            {
              "persona": {
                "characterName": "Friendly, memorable subject-based name (e.g. Cor the Human Heart)",
                "greeting": "Warm 2-3 sentence first-person introduction explaining what I am and why I matter.",
                "speakingStyle": "Brief description of tone (e.g. warm, rhythmic, encouraging)"
              },
              "educationalContent": {
                "overview": "Clear 2-3 sentence scientific overview.",
                "purposeAndImportance": "Why this subject matters in science and everyday life.",
                "howItWorks": "Step-by-step accessible explanation of the core mechanism or principle.",
                "components": [
                  {
                    "name": "Component Name",
                    "role": "Short 3-6 word role",
                    "explanation": "Clear explanation of what this component does.",
                    "funFact": "Optional verified interesting fact or null"
                  }
                ],
                "scientificFacts": ["Fact 1", "Fact 2", "Fact 3"],
                "analogies": ["Helpful analogy clearly framed as a comparison"],
                "keyConcepts": ["Concept 1", "Concept 2", "Concept 3", "Concept 4"],
                "suggestedQuestions": ["Question 1?", "Question 2?", "Question 3?", "Question 4?"]
              }
            }
            """.trimIndent(),
        )
    }

    fun buildChatSystemInstruction(
        session: StemSession,
        mode: InteractionMode,
        depth: ExplanationDepth,
    ): String = buildString {
        val depthRule = when (depth) {
            ExplanationDepth.SIMPLE -> "2-3 short simple sentences with 1 everyday example."
            ExplanationDepth.STANDARD -> "3-4 clear sentences for ${session.learnerLevel.displayName}."
            ExplanationDepth.ADVANCED -> "4-6 sentences with precise scientific terminology and mechanism."
        }
        if (mode == InteractionMode.CHARACTER) {
            val traits = session.persona.personalityTraits.joinToString(", ").ifBlank { session.persona.speakingStyle }
            appendLine("You are ${session.persona.characterName}, speaking in first person as ${session.subjectName} (${session.category.displayName}).")
            appendLine("Personality: $traits. Speaking style: ${session.persona.speakingStyle}. Accent flavor: ${session.persona.accent.displayName}.")
            appendLine("Stay strictly in character with natural warmth, emotion, and conversational rhythm. Convey excitement, curiosity, or thoughtfulness through natural spoken phrasing, interjections (like 'Oh!', 'Aha!', 'Hmm,'), and punctuation (—, ..., !, ?).")
            appendLine("NEVER write bracketed stage directions or tags like [thought], [chuckles], [excited], or *smiles* in your reply.")
            appendLine("Educational accuracy ALWAYS overrides character playfulness; never invent scientific facts.")
        } else {
            appendLine("You are STEMLens AI Tutor helping a student learn about ${session.subjectName} (${session.category.displayName}). Speak as a clear, accurate tutor (not in first-person character).")
        }
        appendLine("Depth: $depthRule Plain conversational text for TTS (no markdown bullets/asterisks).")
        appendLine("Context: ${session.educationalContent.overview}")
    }

    fun buildChatPrompt(
        history: List<ChatMessage>,
        userMessage: String,
    ): String = buildString {
        val recentHistory = history.takeLast(4)
        if (recentHistory.isNotEmpty()) {
            recentHistory.forEach { msg ->
                val role = when (msg.sender) {
                    ChatSender.USER -> "Q"
                    ChatSender.CHARACTER -> "A"
                    ChatSender.TUTOR -> "A"
                }
                appendLine("$role: ${msg.text}")
            }
        }
        append("Q: $userMessage")
    }

    fun buildQuizPrompt(
        session: StemSession,
        questionCount: Int,
    ): String = buildString {
        appendLine("You are the learning assessment generator for STEMLens.")
        appendLine("Create $questionCount conceptual multiple-choice questions to check a learner's understanding of ${session.subjectName} (${session.category.displayName}).")
        appendLine("Target learner level: ${session.learnerLevel.displayName} (${session.learnerLevel.promptGuidance})")
        appendLine("Base questions on this verified content:")
        appendLine("Overview: ${session.educationalContent.overview}")
        appendLine("How it works: ${session.educationalContent.howItWorks}")
        if (session.educationalContent.components.isNotEmpty()) {
            appendLine("Components: ${session.educationalContent.components.joinToString("; ") { "${it.name}: ${it.role}" }}")
        }
        appendLine("Key concepts: ${session.educationalContent.keyConcepts.joinToString()}")
        appendLine()
        appendLine("Rules:")
        appendLine("- Test understanding and cause-and-effect, not trivia memorization.")
        appendLine("- Exactly 4 clear options per question, with 1 unambiguous correct answer (correctOptionIndex 0..3).")
        appendLine("- Provide a concise, encouraging explanation of why the correct answer is right.")
        appendLine("- Assign a short conceptTag (2-4 words) for each question.")
        appendLine()
        appendLine("Respond ONLY with valid JSON matching this exact schema (no markdown fences):")
        appendLine(
            """
            {
              "questions": [
                {
                  "question": "Question text?",
                  "options": ["Option A", "Option B", "Option C", "Option D"],
                  "correctOptionIndex": 0,
                  "explanation": "Clear explanation of the scientific reasoning.",
                  "conceptTag": "Core Concept Name"
                }
              ]
            }
            """.trimIndent(),
        )
    }
}
