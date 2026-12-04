package com.stemlens.app.presentation.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.VoiceAccent
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(uiState = uiState, onUiEvent = viewModel::onUiEvent)
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onUiEvent: (SettingsUiEvent) -> Unit,
) {
    if (uiState.showClearCacheConfirmation) {
        AlertDialog(
            onDismissRequest = { onUiEvent(SettingsUiEvent.OnDismissClearCache) },
            title = { Text("Clear offline history?") },
            text = { Text("This removes all ${uiState.cachedSessionCount} saved STEM subjects, chat transcripts, and quiz scores from this device.") },
            confirmButton = {
                TextButton(onClick = { onUiEvent(SettingsUiEvent.OnConfirmClearCache) }) {
                    Text("Clear All", color = AppTheme.colors.status.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onUiEvent(SettingsUiEvent.OnDismissClearCache) }) {
                    Text("Cancel")
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Settings",
                    style = AppTheme.typography.h3,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
                Text(
                    text = "Tailor explanations, voice, and accessibility",
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.text.secondary,
                )
            }
        }

        // Learner Level
        item {
            SettingsCard(title = "Learner Level") {
                LearnerLevel.entries.forEach { level ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUiEvent(SettingsUiEvent.OnSelectLearnerLevel(level)) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.settings.learnerLevel == level,
                            onClick = { onUiEvent(SettingsUiEvent.OnSelectLearnerLevel(level)) },
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(
                                text = level.displayName,
                                style = AppTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = level.description,
                                style = AppTheme.typography.bodyExtraSmall,
                                color = AppTheme.colors.text.secondary,
                            )
                        }
                    }
                }
            }
        }

        // Voice & Speech
        item {
            SettingsCard(title = "Voice & Speech") {
                ToggleRow(
                    title = "Auto-speak character replies",
                    subtitle = "Automatically read introductions and answers aloud",
                    checked = uiState.settings.autoSpeakResponses,
                    onCheckedChange = { onUiEvent(SettingsUiEvent.OnToggleAutoSpeak(it)) },
                )
                ToggleRow(
                    title = "Enable AI-powered text-to-speech",
                    subtitle = "Gives each character a distinct, expressive voice and natural accent",
                    checked = uiState.settings.useGeminiTts,
                    onCheckedChange = { onUiEvent(SettingsUiEvent.OnToggleUseGeminiTts(it)) },
                )
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = "Character Accent Preference",
                        style = AppTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.colors.text.primary,
                    )
                    Text(
                        text = "Let each subject use its own regional accent, or pick your preferred accent (including Ghanaian English)",
                        style = AppTheme.typography.bodyExtraSmall,
                        color = AppTheme.colors.text.secondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                    VoiceAccent.entries.forEach { accent ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUiEvent(SettingsUiEvent.OnSelectPreferredAccent(accent)) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = uiState.settings.preferredAccent == accent,
                                onClick = { onUiEvent(SettingsUiEvent.OnSelectPreferredAccent(accent)) },
                            )
                            Text(
                                text = accent.displayName,
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.primary,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Speech Rate",
                            style = AppTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AppTheme.colors.text.primary,
                        )
                        Text(
                            text = "${(uiState.settings.speechRate * 100).roundToInt()}%",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.primary,
                        )
                    }
                    Slider(
                        value = uiState.settings.speechRate,
                        onValueChange = { onUiEvent(SettingsUiEvent.OnChangeSpeechRate(it)) },
                        valueRange = 0.6f..1.5f,
                    )
                }
            }
        }

        // Accessibility
        item {
            SettingsCard(title = "Accessibility") {
                ToggleRow(
                    title = "Reduce motion",
                    subtitle = "Turns off floating and tilt animations for motion sensitivity",
                    checked = uiState.settings.reducedMotion,
                    onCheckedChange = { onUiEvent(SettingsUiEvent.OnToggleReducedMotion(it)) },
                )
            }
        }

        // Saved Study Data & About
        item {
            SettingsCard(title = "Saved Study Data & About") {
                Text(
                    text = "${uiState.cachedSessionCount} STEM subjects saved on this device for offline study.",
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.text.secondary,
                )
                if (uiState.cachedSessionCount > 0) {
                    OutlinedButton(
                        onClick = { onUiEvent(SettingsUiEvent.OnRequestClearCache) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 10.dp),
                    ) {
                        Text("Clear Saved History")
                    }
                }
                Text(
                    text = "STEMLens v1.0 • Interactive STEM learning assistant",
                    style = AppTheme.typography.bodyExtraSmall,
                    color = AppTheme.colors.text.secondary,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
        border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = AppTheme.typography.h5,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.text.primary,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = AppTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = AppTheme.colors.text.primary,
            )
            Text(
                text = subtitle,
                style = AppTheme.typography.bodyExtraSmall,
                color = AppTheme.colors.text.secondary,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
