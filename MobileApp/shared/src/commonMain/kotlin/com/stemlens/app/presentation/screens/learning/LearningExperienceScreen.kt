package com.stemlens.app.presentation.screens.learning

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stemlens.app.data.source.speech.SttState
import com.stemlens.app.data.source.speech.TtsPlaybackState
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.ChatSender
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.presentation.components.FloatingSubject25DCanvas
import com.stemlens.app.presentation.components.accentColor
import com.stemlens.app.util.extensions.isKeyboardOpen
import com.stemlens.app.util.permissions.rememberMicrophonePermissionState

@Composable
fun LearningExperienceScreen(
    viewModel: LearningExperienceViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LearningExperienceScreen(
        uiState = uiState,
        onUiEvent = viewModel::onUiEvent,
        onNavigateBack = onNavigateBack,
    )
}

@Composable
fun LearningExperienceScreen(
    uiState: LearningExperienceUiState,
    onUiEvent: (LearningExperienceUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val micPermission = rememberMicrophonePermissionState { granted ->
        if (granted) onUiEvent(LearningExperienceUiEvent.OnToggleVoiceInput)
    }

    val session = uiState.session
    if (uiState.isLoadingSession) {
        Box(
            modifier = Modifier.fillMaxSize().background(AppTheme.colors.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AppTheme.colors.primary)
        }
        return
    }

    if (session == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(AppTheme.colors.background).padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Learning session not found.",
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.text.primary,
            )
        }
        return
    }

    val accentColor = session.category.accentColor()
    val isSpeaking = uiState.ttsState == TtsPlaybackState.SPEAKING
    val keyboardOpen = isKeyboardOpen()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background),
    ) {
        // Clean, uncluttered top bar above the stage
        Surface(
            color = Color(0xFF0E1A20),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = session.persona.characterName,
                        color = Color.White,
                        style = AppTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${session.category.displayName} • ${session.persona.accent.displayName}",
                        color = Color(0xFF93C5D2),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        if (isSpeaking) {
                            onUiEvent(LearningExperienceUiEvent.OnStopSpeaking)
                        } else {
                            onUiEvent(
                                LearningExperienceUiEvent.OnSpeakMessage(
                                    text = session.persona.greeting,
                                    messageId = "greeting",
                                ),
                            )
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isSpeaking) "Stop speaking" else "Speak introduction",
                        tint = if (isSpeaking) Color(0xFF7DD3E8) else Color.White,
                    )
                }

                if (!keyboardOpen) {
                    IconButton(onClick = { onUiEvent(LearningExperienceUiEvent.OnToggleStageExpanded) }) {
                        Icon(
                            imageVector = if (uiState.isStageExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Resize subject view",
                            tint = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        // Interactive Stage — collapses smoothly when keyboard opens so chat has full room
        AnimatedVisibility(
            visible = !keyboardOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            FloatingSubject25DCanvas(
                originalImagePath = session.originalImagePath,
                cutoutImagePath = session.cutoutImagePath,
                hasSegmentationCutout = session.hasSegmentationCutout,
                accentColor = accentColor,
                isSpeaking = isSpeaking,
                speechLevel = uiState.speechLevel,
                isThinking = uiState.isSendingMessage || uiState.ttsState == TtsPlaybackState.SYNTHESIZING,
                reducedMotion = uiState.reducedMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .height(if (uiState.isStageExpanded) 310.dp else 188.dp),
            )
        }

        // Crisp, lightweight underline tab bar (Talk | Learn | Quiz)
        Surface(
            color = AppTheme.colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                ) {
                    LearningTab.entries.forEach { tab ->
                        val selected = uiState.selectedTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUiEvent(LearningExperienceUiEvent.OnSelectTab(tab)) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tab.title,
                                style = AppTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) AppTheme.colors.primary else AppTheme.colors.text.secondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                    .background(if (selected) AppTheme.colors.primary else Color.Transparent),
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = AppTheme.colors.outline.copy(alpha = 0.5f),
                )
            }
        }

        // Active Tab Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (uiState.selectedTab) {
                LearningTab.CHAT -> ChatTabContent(
                    session = session,
                    uiState = uiState,
                    keyboardOpen = keyboardOpen,
                    onUiEvent = onUiEvent,
                    onRequestMicPermission = {
                        if (micPermission.isGranted) {
                            onUiEvent(LearningExperienceUiEvent.OnToggleVoiceInput)
                        } else {
                            micPermission.request()
                        }
                    },
                )

                LearningTab.LEARN -> LearnTabContent(
                    session = session,
                    expandedComponentName = uiState.expandedComponentName,
                    onToggleComponent = { onUiEvent(LearningExperienceUiEvent.OnToggleComponent(it)) },
                    onAskAboutComponent = { componentName ->
                        onUiEvent(LearningExperienceUiEvent.OnSelectTab(LearningTab.CHAT))
                        onUiEvent(
                            LearningExperienceUiEvent.OnClickSuggestedQuestion(
                                "Can you explain how your $componentName works?",
                            ),
                        )
                    },
                )

                LearningTab.QUIZ -> QuizTabContent(
                    session = session,
                    quizState = uiState.quizState,
                    pastAttempts = uiState.pastQuizAttempts,
                    onStartQuiz = { onUiEvent(LearningExperienceUiEvent.OnStartQuiz) },
                    onSelectOption = { onUiEvent(LearningExperienceUiEvent.OnSelectQuizOption(it)) },
                    onNextQuestion = { onUiEvent(LearningExperienceUiEvent.OnNextQuizQuestion) },
                )
            }
        }
    }
}

@Composable
private fun ChatTabContent(
    session: StemSession,
    uiState: LearningExperienceUiState,
    keyboardOpen: Boolean,
    onUiEvent: (LearningExperienceUiEvent) -> Unit,
    onRequestMicPermission: () -> Unit,
) {
    val listState = rememberLazyListState()
    var showDepthMenu by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messages.size, keyboardOpen) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    val isListening = uiState.sttState is SttState.Listening || uiState.sttState is SttState.PartialResult
    val askedQuestions = remember(uiState.messages) {
        uiState.messages.filter { it.sender == ChatSender.USER }.map { it.text.trim().lowercase() }.toSet()
    }
    val remainingSuggestions = remember(session.educationalContent.suggestedQuestions, askedQuestions) {
        session.educationalContent.suggestedQuestions.filter { it.trim().lowercase() !in askedQuestions }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Lightweight inline conversation settings strip (low visual weight, generous breathing room)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isCharacterMode = uiState.interactionMode == InteractionMode.CHARACTER
            Surface(
                color = if (isCharacterMode) AppTheme.colors.primary.copy(alpha = 0.1f) else AppTheme.colors.alternative,
                shape = RoundedCornerShape(50),
                modifier = Modifier.clickable {
                    val nextMode = if (isCharacterMode) InteractionMode.TUTOR else InteractionMode.CHARACTER
                    onUiEvent(LearningExperienceUiEvent.OnSelectMode(nextMode))
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (isCharacterMode) Icons.Rounded.RecordVoiceOver else Icons.Rounded.School,
                        contentDescription = null,
                        tint = AppTheme.colors.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (isCharacterMode) "Character mode" else "AI Tutor mode",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.colors.primary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showDepthMenu = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Depth: ${uiState.explanationDepth.label}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.colors.text.secondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Select explanation depth",
                        tint = AppTheme.colors.text.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                }

                DropdownMenu(
                    expanded = showDepthMenu,
                    onDismissRequest = { showDepthMenu = false },
                ) {
                    ExplanationDepth.entries.forEach { depth ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = depth.label,
                                    fontWeight = if (depth == uiState.explanationDepth) FontWeight.Bold else FontWeight.Normal,
                                    color = if (depth == uiState.explanationDepth) AppTheme.colors.primary else AppTheme.colors.text.primary,
                                )
                            },
                            onClick = {
                                showDepthMenu = false
                                onUiEvent(LearningExperienceUiEvent.OnSelectDepth(depth))
                            },
                        )
                    }
                }
            }
        }

        // Spacious conversation thread
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.messages, key = { it.id }) { message ->
                ChatMessageBubble(
                    message = message,
                    characterName = session.persona.characterName,
                    isCurrentlySpoken = uiState.ttsState == TtsPlaybackState.SPEAKING &&
                        uiState.activeTtsMessageId == message.id,
                    onSpeak = {
                        onUiEvent(LearningExperienceUiEvent.OnSpeakMessage(message.ttsScript, message.id))
                    },
                    onStop = { onUiEvent(LearningExperienceUiEvent.OnStopSpeaking) },
                )
            }

            if (uiState.isSendingMessage) {
                item {
                    Surface(
                        color = AppTheme.colors.surfaceContainer,
                        border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                            Text(
                                text = if (uiState.interactionMode == InteractionMode.CHARACTER) {
                                    "${session.persona.characterName} is thinking…"
                                } else {
                                    "AI Tutor is preparing an explanation…"
                                },
                                style = AppTheme.typography.bodyExtraSmall,
                                color = AppTheme.colors.text.secondary,
                            )
                        }
                    }
                }
            }
        }

        // Quick suggested questions — hidden while typing or keyboard open to keep composer airy
        AnimatedVisibility(
            visible = remainingSuggestions.isNotEmpty() && !uiState.isSendingMessage && !keyboardOpen && uiState.inputText.isBlank(),
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(remainingSuggestions, key = { it }) { question ->
                    Surface(
                        color = AppTheme.colors.surfaceContainer,
                        border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable {
                            onUiEvent(LearningExperienceUiEvent.OnClickSuggestedQuestion(question))
                        },
                    ) {
                        Text(
                            text = question,
                            fontSize = 12.sp,
                            color = AppTheme.colors.text.primary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Inline error banner
        val errorBanner = uiState.chatError ?: (uiState.sttState as? SttState.Error)?.message
        if (!errorBanner.isNullOrBlank()) {
            Surface(
                color = AppTheme.colors.status.errorContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = errorBanner,
                    color = AppTheme.colors.status.error,
                    style = AppTheme.typography.bodyExtraSmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        // Keyboard-avoiding bottom composer bar (flush above IME when open, flush above nav bar when closed)
        Surface(
            color = AppTheme.colors.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
        ) {
            Column {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = AppTheme.colors.outline.copy(alpha = 0.5f),
                )
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (uiState.isSttAvailable) {
                        Surface(
                            color = if (isListening) AppTheme.colors.status.error else AppTheme.colors.alternative,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp),
                        ) {
                            IconButton(onClick = onRequestMicPermission) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Stop listening" else "Ask by voice",
                                    tint = if (isListening) Color.White else AppTheme.colors.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.inputText,
                        onValueChange = { onUiEvent(LearningExperienceUiEvent.OnInputChanged(it)) },
                        placeholder = {
                            Text(
                                text = if (isListening) {
                                    "Listening…"
                                } else if (uiState.interactionMode == InteractionMode.CHARACTER) {
                                    "Ask ${session.persona.characterName}…"
                                } else {
                                    "Ask AI Tutor…"
                                },
                                style = AppTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        textStyle = AppTheme.typography.bodySmall,
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AppTheme.colors.background,
                            unfocusedContainerColor = AppTheme.colors.background,
                            focusedBorderColor = AppTheme.colors.primary,
                            unfocusedBorderColor = AppTheme.colors.outline.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.weight(1f),
                    )

                    val canSend = uiState.inputText.isNotBlank() && !uiState.isSendingMessage
                    Surface(
                        color = if (canSend) AppTheme.colors.primary else AppTheme.colors.outline.copy(alpha = 0.35f),
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp),
                    ) {
                        IconButton(
                            onClick = { onUiEvent(LearningExperienceUiEvent.OnSendMessage) },
                            enabled = canSend,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send question",
                                tint = if (canSend) AppTheme.colors.onPrimary else AppTheme.colors.text.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    characterName: String,
    isCurrentlySpoken: Boolean,
    onSpeak: () -> Unit,
    onStop: () -> Unit,
) {
    val isUser = message.sender == ChatSender.USER
    val bubbleColor = when (message.sender) {
        ChatSender.USER -> AppTheme.colors.primary
        ChatSender.CHARACTER -> AppTheme.colors.surfaceContainer
        ChatSender.TUTOR -> AppTheme.colors.alternative
    }
    val textColor = if (isUser) AppTheme.colors.onPrimary else AppTheme.colors.text.primary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = bubbleColor,
            border = if (isUser) null else BorderStroke(0.8.dp, AppTheme.colors.outline.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 20.dp,
            ),
            modifier = Modifier.fillMaxWidth(0.88f),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (message.sender == ChatSender.CHARACTER) characterName else "AI Tutor",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppTheme.colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = if (isCurrentlySpoken) onStop else onSpeak,
                            modifier = Modifier.size(26.dp),
                        ) {
                            Icon(
                                imageVector = if (isCurrentlySpoken) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isCurrentlySpoken) "Stop audio" else "Read aloud",
                                tint = AppTheme.colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = message.displayText,
                    style = AppTheme.typography.bodySmall.copy(lineHeight = 21.sp),
                    color = textColor,
                )
            }
        }
    }
}
