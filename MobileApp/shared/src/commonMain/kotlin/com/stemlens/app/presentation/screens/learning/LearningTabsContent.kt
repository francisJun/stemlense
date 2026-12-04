package com.stemlens.app.presentation.screens.learning

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.QuizAttempt
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.presentation.components.accentColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LearnTabContent(
    session: StemSession,
    expandedComponentName: String?,
    onToggleComponent: (String) -> Unit,
    onAskAboutComponent: (String) -> Unit,
) {
    val content = session.educationalContent
    val accent = session.category.accentColor()

    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!session.uncertaintyNote.isNullOrBlank()) {
            item {
                Surface(
                    color = AppTheme.colors.status.warningContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Note: ${session.uncertaintyNote}",
                        style = AppTheme.typography.bodyExtraSmall,
                        color = AppTheme.colors.text.primary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        if (content.overview.isNotBlank()) {
            item {
                EducationalSectionCard(title = "What It Is", body = content.overview)
            }
        }

        if (content.purposeAndImportance.isNotBlank()) {
            item {
                EducationalSectionCard(title = "Why It Matters", body = content.purposeAndImportance)
            }
        }

        if (content.howItWorks.isNotBlank()) {
            item {
                EducationalSectionCard(title = "How It Works", body = content.howItWorks)
            }
        }

        // Interactive Component Explorer — only shown when real verified components exist
        if (content.components.isNotEmpty()) {
            item {
                Text(
                    text = "Explore Components (${content.components.size})",
                    style = AppTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
            }
            items(content.components, key = { it.name }) { component ->
                val isExpanded = expandedComponentName == component.name
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    border = if (isExpanded) BorderStroke(1.5.dp, accent) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleComponent(component.name) },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = component.name,
                                    style = AppTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.colors.text.primary,
                                )
                                if (component.role.isNotBlank()) {
                                    Text(
                                        text = component.role,
                                        style = AppTheme.typography.bodyExtraSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = AppTheme.colors.text.secondary,
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = component.explanation,
                                    style = AppTheme.typography.bodySmall,
                                    color = AppTheme.colors.text.primary,
                                )
                                component.funFact?.let { fact ->
                                    Surface(
                                        color = accent.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = "Fact: $fact",
                                            style = AppTheme.typography.bodyExtraSmall,
                                            color = AppTheme.colors.text.primary,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                                TextButton(onClick = { onAskAboutComponent(component.name) }) {
                                    Text("Ask ${session.persona.characterName} about this →")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (content.scientificFacts.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Scientific Facts",
                                style = AppTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                        }
                        content.scientificFacts.forEach { fact ->
                            Text(
                                text = "• $fact",
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.primary,
                            )
                        }
                    }
                }
            }
        }

        if (content.analogies.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.alternative),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = AppTheme.colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Helpful Analogies (Simplified)",
                                style = AppTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                        }
                        content.analogies.forEach { analogy ->
                            Text(
                                text = "• $analogy",
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.primary,
                            )
                        }
                    }
                }
            }
        }

        if (content.keyConcepts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Key STEM Concepts",
                        style = AppTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.text.primary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        content.keyConcepts.forEach { concept ->
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = concept,
                                    color = accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EducationalSectionCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = AppTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.text.primary,
            )
            Text(
                text = body,
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.text.secondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuizTabContent(
    session: StemSession,
    quizState: QuizSessionState,
    pastAttempts: List<QuizAttempt>,
    onStartQuiz: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
) {
    val question = quizState.currentQuestion
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        when {
            quizState.isLoading -> {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(color = AppTheme.colors.primary)
                        Text(
                            text = "Crafting conceptual questions for ${session.subjectName}…",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.text.secondary,
                        )
                    }
                }
            }

            quizState.errorMessage != null -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Quiz unavailable",
                                style = AppTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = quizState.errorMessage,
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.secondary,
                            )
                            Button(onClick = onStartQuiz, shape = RoundedCornerShape(12.dp)) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }

            quizState.isFinished -> {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = "Quiz Complete!",
                                    style = AppTheme.typography.h4,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.colors.text.primary,
                                )
                            }
                            Text(
                                text = "You scored ${quizState.correctCount} out of ${quizState.questions.size}",
                                style = AppTheme.typography.h5,
                                color = AppTheme.colors.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            val toRevisit = quizState.missedConcepts.distinct()
                            if (toRevisit.isNotEmpty()) {
                                Text(
                                    text = "Concepts to revisit:",
                                    style = AppTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppTheme.colors.text.primary,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    toRevisit.forEach { concept ->
                                        Surface(
                                            color = AppTheme.colors.status.warningContainer,
                                            shape = RoundedCornerShape(50),
                                        ) {
                                            Text(
                                                text = concept,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AppTheme.colors.text.primary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Great mastery! You nailed every concept in this check.",
                                    style = AppTheme.typography.bodySmall,
                                    color = AppTheme.colors.text.secondary,
                                )
                            }
                            Button(onClick = onStartQuiz, shape = RoundedCornerShape(14.dp)) {
                                Text("Generate a Fresh Quiz")
                            }
                        }
                    }
                }
            }

            question != null -> {
                val answered = quizState.selectedOptionIndex != null

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Question ${quizState.currentIndex + 1} of ${quizState.questions.size}",
                                style = AppTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.primary,
                            )
                            Text(
                                text = question.conceptTag,
                                style = AppTheme.typography.bodyExtraSmall,
                                color = AppTheme.colors.text.secondary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (quizState.currentIndex + 1f) / quizState.questions.size.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = question.question,
                                style = AppTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )

                            question.options.forEachIndexed { idx, optionText ->
                                val isSelected = quizState.selectedOptionIndex == idx
                                val isCorrect = idx == question.correctOptionIndex
                                val borderColor = when {
                                    !answered -> AppTheme.colors.outline.copy(alpha = 0.4f)
                                    isCorrect -> Color(0xFF10B981)
                                    isSelected && !isCorrect -> AppTheme.colors.status.error
                                    else -> AppTheme.colors.outline.copy(alpha = 0.25f)
                                }
                                val bgColor = when {
                                    !answered -> AppTheme.colors.background
                                    isCorrect -> Color(0xFF10B981).copy(alpha = 0.14f)
                                    isSelected && !isCorrect -> AppTheme.colors.status.errorContainer
                                    else -> AppTheme.colors.background
                                }

                                Surface(
                                    color = bgColor,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) { onSelectOption(idx) },
                                ) {
                                    Text(
                                        text = optionText,
                                        style = AppTheme.typography.bodySmall,
                                        fontWeight = if (isSelected || (answered && isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
                                        color = AppTheme.colors.text.primary,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }

                            if (answered) {
                                val gotItRight = quizState.selectedOptionIndex == question.correctOptionIndex
                                Surface(
                                    color = if (gotItRight) Color(0xFF10B981).copy(alpha = 0.12f) else AppTheme.colors.alternative,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = if (gotItRight) "Spot on!" else "Let's review why:",
                                            style = AppTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (gotItRight) Color(0xFF10B981) else AppTheme.colors.primary,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = question.explanation,
                                            style = AppTheme.typography.bodyExtraSmall,
                                            color = AppTheme.colors.text.primary,
                                        )
                                    }
                                }

                                Button(
                                    onClick = onNextQuestion,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        if (quizState.currentIndex + 1 < quizState.questions.size) {
                                            "Next Question"
                                        } else {
                                            "View Score Summary"
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = AppTheme.colors.primary,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "Check your understanding",
                                style = AppTheme.typography.h5,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = "Take a short 4-question conceptual quiz tailored to ${session.subjectName} with instant explanations.",
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.secondary,
                            )
                            Button(onClick = onStartQuiz, shape = RoundedCornerShape(14.dp)) {
                                Text("Start Learning Check")
                            }
                            if (pastAttempts.isNotEmpty()) {
                                val latest = pastAttempts.first()
                                OutlinedButton(onClick = onStartQuiz, shape = RoundedCornerShape(14.dp)) {
                                    Text("Last score: ${latest.score}/${latest.totalQuestions} • Retake")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
