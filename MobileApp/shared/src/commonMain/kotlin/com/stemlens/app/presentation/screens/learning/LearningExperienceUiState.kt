package com.stemlens.app.presentation.screens.learning

import com.stemlens.app.data.source.speech.SttState
import com.stemlens.app.data.source.speech.TtsPlaybackState
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.QuizAttempt
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemSession

enum class LearningTab(val title: String) {
    CHAT("Talk"),
    LEARN("Learn"),
    QUIZ("Quiz"),
}

data class QuizSessionState(
    val isLoading: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val correctCount: Int = 0,
    val missedConcepts: List<String> = emptyList(),
    val isFinished: Boolean = false,
    val errorMessage: String? = null,
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class LearningExperienceUiState(
    val session: StemSession? = null,
    val isLoadingSession: Boolean = true,
    val selectedTab: LearningTab = LearningTab.CHAT,
    val isStageExpanded: Boolean = false,
    val reducedMotion: Boolean = false,
    // Chat
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val interactionMode: InteractionMode = InteractionMode.CHARACTER,
    val explanationDepth: ExplanationDepth = ExplanationDepth.STANDARD,
    val isSendingMessage: Boolean = false,
    val chatError: String? = null,
    // Voice
    val ttsState: TtsPlaybackState = TtsPlaybackState.IDLE,
    val activeTtsMessageId: String? = null,
    val speechLevel: Float = 0f,
    val sttState: SttState = SttState.Idle,
    val isSttAvailable: Boolean = false,
    // Learn
    val expandedComponentName: String? = null,
    // Quiz
    val quizState: QuizSessionState = QuizSessionState(),
    val pastQuizAttempts: List<QuizAttempt> = emptyList(),
)

sealed interface LearningExperienceUiEvent {
    data class OnSelectTab(val tab: LearningTab) : LearningExperienceUiEvent
    data object OnToggleStageExpanded : LearningExperienceUiEvent
    data class OnInputChanged(val text: String) : LearningExperienceUiEvent
    data object OnSendMessage : LearningExperienceUiEvent
    data class OnClickSuggestedQuestion(val question: String) : LearningExperienceUiEvent
    data class OnSelectMode(val mode: InteractionMode) : LearningExperienceUiEvent
    data class OnSelectDepth(val depth: ExplanationDepth) : LearningExperienceUiEvent
    data class OnSpeakMessage(val text: String, val messageId: String?) : LearningExperienceUiEvent
    data object OnStopSpeaking : LearningExperienceUiEvent
    data object OnToggleVoiceInput : LearningExperienceUiEvent
    data class OnToggleComponent(val componentName: String) : LearningExperienceUiEvent
    data object OnStartQuiz : LearningExperienceUiEvent
    data class OnSelectQuizOption(val optionIndex: Int) : LearningExperienceUiEvent
    data object OnNextQuizQuestion : LearningExperienceUiEvent
}
