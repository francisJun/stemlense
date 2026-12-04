package com.stemlens.app.presentation.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.presentation.components.accentColor
import com.stemlens.app.presentation.components.resolveStemImageModel

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateToSession: (String) -> Unit,
    onNavigateToScan: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        uiState = uiState,
        onUiEvent = { event ->
            when (event) {
                is HistoryUiEvent.OnClickSession -> onNavigateToSession(event.sessionId)
                HistoryUiEvent.OnClickScanNew -> onNavigateToScan()
                else -> viewModel.onUiEvent(event)
            }
        },
    )
}

@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onUiEvent: (HistoryUiEvent) -> Unit,
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AppTheme.colors.primary,
        selectedLabelColor = AppTheme.colors.onPrimary,
        containerColor = AppTheme.colors.surfaceContainer,
        labelColor = AppTheme.colors.text.primary,
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header with single-line Offline Ready pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "History",
                        style = AppTheme.typography.h3,
                        fontWeight = FontWeight.Bold,
                        color = AppTheme.colors.text.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Saved on your device for offline study",
                        style = AppTheme.typography.bodySmall,
                        color = AppTheme.colors.text.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = Color(0xFF15803D).copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color(0xFF15803D).copy(alpha = 0.22f)),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Offline Ready",
                            color = Color(0xFF15803D),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        if (uiState.sessions.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { onUiEvent(HistoryUiEvent.OnSearchChanged(it)) },
                    placeholder = {
                        Text(
                            text = "Filter explored subjects…",
                            style = AppTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AppTheme.colors.text.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    textStyle = AppTheme.typography.bodySmall,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AppTheme.colors.surfaceContainer,
                        unfocusedContainerColor = AppTheme.colors.surfaceContainer,
                        focusedBorderColor = AppTheme.colors.primary,
                        unfocusedBorderColor = AppTheme.colors.outline.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { onUiEvent(HistoryUiEvent.OnSelectCategory(null)) },
                            colors = chipColors,
                            label = { Text("All (${uiState.sessions.size})", maxLines = 1, softWrap = false) },
                        )
                    }
                    items(StemCategory.entries) { category ->
                        val count = uiState.sessions.count { it.category == category }
                        if (count > 0) {
                            FilterChip(
                                selected = uiState.selectedCategory == category,
                                onClick = { onUiEvent(HistoryUiEvent.OnSelectCategory(category)) },
                                colors = chipColors,
                                label = { Text("${category.displayName} ($count)", maxLines = 1, softWrap = false) },
                            )
                        }
                    }
                }
            }
        }

        if (uiState.filteredSessions.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AppTheme.colors.surfaceContainer,
                    border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AppTheme.colors.alternative),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = AppTheme.colors.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = if (uiState.sessions.isEmpty()) "No explored subjects yet" else "No matching subjects",
                            style = AppTheme.typography.h5,
                            fontWeight = FontWeight.Bold,
                            color = AppTheme.colors.text.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Scan any textbook diagram, scientific tool, plant, or everyday object to save its explanations, chats, and quizzes here.",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.text.secondary,
                            textAlign = TextAlign.Center,
                        )
                        if (uiState.sessions.isEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { onUiEvent(HistoryUiEvent.OnClickScanNew) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start Your First Scan", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        } else {
            items(uiState.filteredSessions, key = { it.id }) { session ->
                HistorySessionRow(
                    session = session,
                    onClick = { onUiEvent(HistoryUiEvent.OnClickSession(session.id)) },
                    onDelete = { onUiEvent(HistoryUiEvent.OnDeleteSession(session.id)) },
                )
            }
        }
    }
}

@Composable
private fun HistorySessionRow(
    session: StemSession,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val accent = session.category.accentColor()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
        border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF132229)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = resolveStemImageModel(session.cutoutImagePath ?: session.originalImagePath),
                    contentDescription = session.subjectName,
                    contentScale = if (session.hasSegmentationCutout) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(if (session.hasSegmentationCutout) 4.dp else 0.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = session.subjectName,
                    style = AppTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AppTheme.colors.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = session.persona.characterName,
                    style = AppTheme.typography.bodyExtraSmall,
                    color = AppTheme.colors.text.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = session.category.displayName,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    if (session.bestQuizScore != null && session.bestQuizTotal != null) {
                        Surface(
                            color = AppTheme.colors.alternative,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "Best Quiz: ${session.bestQuizScore}/${session.bestQuizTotal}",
                                color = AppTheme.colors.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete session",
                    tint = AppTheme.colors.text.secondary,
                )
            }
        }
    }
}
