package com.stemlens.app.presentation.screens.explore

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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.stemlens.app.data.source.local.PreScannedSubject
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.presentation.components.accentColor
import com.stemlens.app.presentation.components.icon
import com.stemlens.app.presentation.components.resolveStemImageModel

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToSession: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.pendingOpenSessionId) {
        val id = uiState.pendingOpenSessionId ?: return@LaunchedEffect
        viewModel.onNavigationHandled()
        onNavigateToSession(id)
    }

    ExploreScreen(
        uiState = uiState,
        onUiEvent = { event ->
            when (event) {
                is ExploreUiEvent.OnClickSavedSession -> onNavigateToSession(event.sessionId)
                ExploreUiEvent.OnClickOpenScanner -> onNavigateToScan()
                else -> viewModel.onUiEvent(event)
            }
        },
    )
}

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    onUiEvent: (ExploreUiEvent) -> Unit,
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
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Explore STEM",
                    style = AppTheme.typography.h3,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
                Text(
                    text = "Tap any subject below to meet it, ask questions, and test your knowledge",
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.text.secondary,
                )
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { onUiEvent(ExploreUiEvent.OnSearchChanged(it)) },
                placeholder = {
                    Text(
                        text = "Search heart, microscope, circuits…",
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
                        onClick = { onUiEvent(ExploreUiEvent.OnSelectCategory(null)) },
                        colors = chipColors,
                        label = { Text("All", maxLines = 1, softWrap = false) },
                    )
                }
                items(StemCategory.entries) { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { onUiEvent(ExploreUiEvent.OnSelectCategory(category)) },
                        colors = chipColors,
                        label = { Text(category.displayName, maxLines = 1, softWrap = false) },
                    )
                }
            }
        }

        item {
            Text(
                text = "Interactive Specimens",
                style = AppTheme.typography.h5,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.text.primary,
            )
        }

        items(uiState.filteredPreScanned, key = { it.id }) { subject ->
            PreScannedSpecimenCard(
                subject = subject,
                onClick = { onUiEvent(ExploreUiEvent.OnClickPreScanned(subject.id)) },
            )
        }

        if (uiState.filteredUserScans.isNotEmpty()) {
            item {
                Text(
                    text = "Your Scanned Subjects",
                    style = AppTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
            }
            items(uiState.filteredUserScans, key = { it.id }) { session ->
                val color = session.category.accentColor()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUiEvent(ExploreUiEvent.OnClickSavedSession(session.id)) },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(session.category.icon(), contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.subjectName,
                                style = AppTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.text.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = session.educationalContent.overview,
                                style = AppTheme.typography.bodyExtraSmall,
                                color = AppTheme.colors.text.secondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = AppTheme.colors.text.secondary,
                        )
                    }
                }
            }
        }

        // Scan your own object CTA
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AppTheme.colors.surfaceContainer,
                border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Have your own object or diagram?",
                        style = AppTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.colors.text.primary,
                    )
                    Text(
                        text = "Point your camera at any object or textbook diagram around you to explore it interactively.",
                        style = AppTheme.typography.bodyExtraSmall,
                        color = AppTheme.colors.text.secondary,
                    )
                    OutlinedButton(
                        onClick = { onUiEvent(ExploreUiEvent.OnClickOpenScanner) },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open STEM Scanner", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun PreScannedSpecimenCard(
    subject: PreScannedSubject,
    onClick: () -> Unit,
) {
    val color = subject.category.accentColor()
    val imageModel = resolveStemImageModel("${PreScannedSubject.BUNDLED_IMAGE_PREFIX}${subject.bundledImageKey}")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppTheme.colors.surfaceContainer,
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
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF132229)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = subject.subjectName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = subject.subjectName,
                        style = AppTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTheme.colors.text.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        color = color.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = subject.category.displayName,
                            color = color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = subject.subtitle,
                    style = AppTheme.typography.bodyExtraSmall,
                    color = AppTheme.colors.text.secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Meet ${subject.persona.characterName}",
                    style = AppTheme.typography.bodyExtraSmall,
                    color = AppTheme.colors.primary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Explore",
                tint = AppTheme.colors.text.secondary,
            )
        }
    }
}
