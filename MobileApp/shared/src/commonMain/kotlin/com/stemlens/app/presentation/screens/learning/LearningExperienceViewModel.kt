package com.stemlens.app.presentation.screens.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.StemChatRepository
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemQuizRepository
import com.stemlens.app.data.repository.StemSessionRepository
import com.stemlens.app.data.source.speech.SpeechToTextEngine
import com.stemlens.app.data.source.speech.SttState
import com.stemlens.app.data.source.speech.TextToSpeechEngine
import com.stemlens.app.data.source.speech.VoiceSynthesisSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LearningExperienceViewModel(
    private val sessionId: String,
    private val sessionRepository: StemSessionRepository,
    private val chatRepository: StemChatRepository,
    private val quizRepository: StemQuizRepository,
    private val preferencesRepository: StemPreferencesRepository,
    private val ttsEngine: TextToSpeechEngine,
    private val sttEngine: SpeechToTextEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LearningExperienceUiState(isSttAvailable = sttEngine.isAvailable),
    )
    val uiState: StateFlow<LearningExperienceUiState> = _uiState.asStateFlow()

    private var hasAutoSpokenGreeting = false

    init {
        viewModelScope.launch { sessionRepository.markSessionAccessed(sessionId) }
        observeSession()
        observeMessages()
        observePreferences()
        observeVoice()
        observeQuizAttempts()
    }

    private fun observeSession() = viewModelScope.launch {
        sessionRepository.observeSession(sessionId).collectLatest { session ->
            _uiState.update { it.copy(session = session, isLoadingSession = false) }
            if (session != null && !hasAutoSpokenGreeting) {
                hasAutoSpokenGreeting = true
                chatRepository.saveGreetingIfEmpty(session)
                val settings = preferencesRepository.settings.value
                if (settings.autoSpeakResponses && session.persona.greeting.isNotBlank()) {
                    ttsEngine.speak(
                        text = session.persona.greeting,
                        messageId = "greeting",
                        speechRate = settings.speechRate,
                        preferAiVoice = settings.useGeminiTts,
                        voiceSpec = VoiceSynthesisSpec.fromPersona(
                            persona = session.persona,
                            accentOverride = settings.preferredAccent,
                        ),
                    )
                }
            }
        }
    }

    private fun observeMessages() = viewModelScope.launch {
        chatRepository.observeMessages(sessionId).collectLatest { messages ->
            _uiState.update { it.copy(messages = messages) }
        }
    }

    private fun observePreferences() = viewModelScope.launch {
        preferencesRepository.settings.collectLatest { settings ->
            _uiState.update { it.copy(reducedMotion = settings.reducedMotion) }
        }
    }

    private fun observeVoice() {
        viewModelScope.launch {
            ttsEngine.playbackState.collectLatest { state ->
                _uiState.update { it.copy(ttsState = state) }
            }
        }
        viewModelScope.launch {
            ttsEngine.activeMessageId.collectLatest { msgId ->
                _uiState.update { it.copy(activeTtsMessageId = msgId) }
            }
        }
        viewModelScope.launch {
            ttsEngine.speechLevel.collectLatest { level ->
                _uiState.update { it.copy(speechLevel = level) }
            }
        }
        viewModelScope.launch {
            sttEngine.state.collectLatest { stt ->
                _uiState.update { it.copy(sttState = stt) }
                when (stt) {
                    is SttState.PartialResult -> {
                        _uiState.update { it.copy(inputText = stt.text) }
                    }

                    is SttState.FinalResult -> {
                        _uiState.update { it.copy(inputText = stt.text) }
                        sttEngine.clearState()
                        sendMessage(stt.text)
                    }

                    else -> Unit
                }
            }
        }
    }

    private fun observeQuizAttempts() = viewModelScope.launch {
        quizRepository.observeAttempts(sessionId).collectLatest { attempts ->
            _uiState.update { it.copy(pastQuizAttempts = attempts) }
        }
    }

    fun onUiEvent(event: LearningExperienceUiEvent) {
        when (event) {
            is LearningExperienceUiEvent.OnSelectTab -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }

            LearningExperienceUiEvent.OnToggleStageExpanded -> {
                _uiState.update { it.copy(isStageExpanded = !it.isStageExpanded) }
            }

            is LearningExperienceUiEvent.OnInputChanged -> {
                _uiState.update { it.copy(inputText = event.text, chatError = null) }
            }

            LearningExperienceUiEvent.OnSendMessage -> {
                sendMessage(_uiState.value.inputText)
            }

            is LearningExperienceUiEvent.OnClickSuggestedQuestion -> {
                sendMessage(event.question)
            }

            is LearningExperienceUiEvent.OnSelectMode -> {
                _uiState.update { it.copy(interactionMode = event.mode) }
            }

            is LearningExperienceUiEvent.OnSelectDepth -> {
                _uiState.update { it.copy(explanationDepth = event.depth) }
            }

            is LearningExperienceUiEvent.OnSpeakMessage -> {
                val settings = preferencesRepository.settings.value
                val persona = _uiState.value.session?.persona
                val voiceSpec = if (persona != null) {
                    VoiceSynthesisSpec.fromPersona(
                        persona = persona,
                        accentOverride = settings.preferredAccent,
                    )
                } else {
                    VoiceSynthesisSpec()
                }
                ttsEngine.speak(
                    text = event.text,
                    messageId = event.messageId,
                    speechRate = settings.speechRate,
                    preferAiVoice = settings.useGeminiTts,
                    voiceSpec = voiceSpec,
                )
            }

            LearningExperienceUiEvent.OnStopSpeaking -> ttsEngine.stop()

            LearningExperienceUiEvent.OnToggleVoiceInput -> {
                if (_uiState.value.sttState is SttState.Listening || _uiState.value.sttState is SttState.PartialResult) {
                    sttEngine.stopListening()
                } else {
                    ttsEngine.stop()
                    sttEngine.startListening()
                }
            }

            is LearningExperienceUiEvent.OnToggleComponent -> {
                _uiState.update {
                    val next = if (it.expandedComponentName == event.componentName) null else event.componentName
                    it.copy(expandedComponentName = next)
                }
            }

            LearningExperienceUiEvent.OnStartQuiz -> startQuiz()

            is LearningExperienceUiEvent.OnSelectQuizOption -> selectQuizOption(event.optionIndex)

            LearningExperienceUiEvent.OnNextQuizQuestion -> advanceQuiz()
        }
    }

    private fun sendMessage(rawText: String) {
        val text = rawText.trim()
        val session = _uiState.value.session ?: return
        if (text.isEmpty() || _uiState.value.isSendingMessage) return

        viewModelScope.launch {
            ttsEngine.stop()
            _uiState.update {
                it.copy(inputText = "", isSendingMessage = true, chatError = null)
            }
            val mode = _uiState.value.interactionMode
            val depth = _uiState.value.explanationDepth

            chatRepository.sendMessage(
                session = session,
                userText = text,
                mode = mode,
                depth = depth,
            ).onSuccess { reply ->
                _uiState.update { it.copy(isSendingMessage = false) }
                val settings = preferencesRepository.settings.value
                if (settings.autoSpeakResponses) {
                    ttsEngine.speak(
                        text = reply.ttsScript,
                        messageId = reply.id,
                        speechRate = settings.speechRate,
                        preferAiVoice = settings.useGeminiTts,
                        voiceSpec = VoiceSynthesisSpec.fromPersona(
                            persona = session.persona,
                            accentOverride = settings.preferredAccent,
                        ),
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSendingMessage = false,
                        chatError = error.message
                            ?: "Unable to reach AI right now. Your saved notes remain available offline in the Learn tab.",
                    )
                }
            }
        }
    }

    private fun startQuiz() {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(quizState = QuizSessionState(isLoading = true))
            }
            quizRepository.generateQuiz(session = session, questionCount = 4)
                .onSuccess { questions ->
                    _uiState.update {
                        it.copy(
                            quizState = QuizSessionState(
                                isLoading = false,
                                questions = questions,
                            ),
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            quizState = QuizSessionState(
                                isLoading = false,
                                errorMessage = error.message
                                    ?: "Could not generate a quiz right now. Check your connection and try again.",
                            ),
                        )
                    }
                }
        }
    }

    private fun selectQuizOption(optionIndex: Int) {
        val quiz = _uiState.value.quizState
        val current = quiz.currentQuestion ?: return
        if (quiz.selectedOptionIndex != null) return

        val isCorrect = optionIndex == current.correctOptionIndex
        val updatedCorrect = if (isCorrect) quiz.correctCount + 1 else quiz.correctCount
        val updatedMissed = if (isCorrect) quiz.missedConcepts else quiz.missedConcepts + current.conceptTag

        _uiState.update {
            it.copy(
                quizState = quiz.copy(
                    selectedOptionIndex = optionIndex,
                    correctCount = updatedCorrect,
                    missedConcepts = updatedMissed,
                ),
            )
        }
    }

    private fun advanceQuiz() {
        val quiz = _uiState.value.quizState
        val nextIndex = quiz.currentIndex + 1
        if (nextIndex < quiz.questions.size) {
            _uiState.update {
                it.copy(
                    quizState = quiz.copy(
                        currentIndex = nextIndex,
                        selectedOptionIndex = null,
                    ),
                )
            }
        } else {
            _uiState.update {
                it.copy(quizState = quiz.copy(isFinished = true))
            }
            viewModelScope.launch {
                quizRepository.recordAttempt(
                    sessionId = sessionId,
                    score = quiz.correctCount,
                    totalQuestions = quiz.questions.size,
                    conceptsToRevisit = quiz.missedConcepts,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.stop()
        sttEngine.stopListening()
    }
}
