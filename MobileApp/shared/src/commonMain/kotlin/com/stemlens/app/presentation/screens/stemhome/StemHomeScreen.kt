package com.stemlens.app.presentation.screens.stemhome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.generated.resources.Res
import com.stemlens.app.generated.resources.stemlens_app_icon
import com.stemlens.app.presentation.components.accentColor
import com.stemlens.app.presentation.components.icon
import com.stemlens.app.presentation.components.resolveStemImageModel
import org.jetbrains.compose.resources.painterResource

@Composable
fun StemHomeScreen(
    viewModel: StemHomeViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToSession: (String) -> Unit,
    onNavigateToExplore: (StemCategory) -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StemHomeScreen(
        uiState = uiState,
        onUiEvent = { event ->
            when (event) {
                StemHomeUiEvent.OnClickScan -> onNavigateToScan()
                is StemHomeUiEvent.OnClickSession -> onNavigateToSession(event.sessionId)
                is StemHomeUiEvent.OnClickCategory -> onNavigateToExplore(event.category)
                StemHomeUiEvent.OnClickViewHistory -> onNavigateToHistory()
            }
        },
    )
}

@Composable
fun StemHomeScreen(
    uiState: StemHomeUiState,
    onUiEvent: (StemHomeUiEvent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header with single-line level badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.stemlens_app_icon),
                        contentDescription = "STEMLens",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp)),
                    )
                    Column {
                        Text(
                            text = "STEMLens",
                            style = AppTheme.typography.h3,
                            fontWeight = FontWeight.Bold,
                            color = AppTheme.colors.text.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Interactive field guide & science lab",
                            style = AppTheme.typography.bodySmall,
                            color = AppTheme.colors.text.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AppTheme.colors.alternative,
                    border = BorderStroke(1.dp, AppTheme.colors.primary.copy(alpha = 0.2f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = AppTheme.colors.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = uiState.learnerLevel.displayName.substringBefore(" ("),
                            style = AppTheme.typography.bodyExtraSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppTheme.colors.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // Clean, editorial STEM Scanner Hero Card (no cliché neon gradient or sparkles)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF132229),
                border = BorderStroke(1.dp, Color(0xFF233944)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUiEvent(StemHomeUiEvent.OnClickScan) },
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1F3B47)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusWeak,
                                contentDescription = null,
                                tint = Color(0xFF7DD3E8),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = "LIVE STEM SCANNER",
                            color = Color(0xFF93C5D2),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    Text(
                        text = "Scan any STEM object or diagram",
                        color = Color.White,
                        style = AppTheme.typography.h4,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = "Point your camera at a heart diagram, leaf, circuit, microscope, or textbook figure to bring it to life and ask how it works.",
                        color = Color(0xFFCBD5E1),
                        style = AppTheme.typography.bodySmall,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = { onUiEvent(StemHomeUiEvent.OnClickScan) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F2933),
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Open STEM Scanner",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // Quick Learning Stats
        if (uiState.totalExploredCount > 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        value = uiState.totalExploredCount.toString(),
                        label = "Subjects Explored",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = uiState.totalQuizzesCompleted.toString(),
                        label = "Quizzes Completed",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // STEM Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Explore by Subject",
                    style = AppTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(StemCategory.entries) { category ->
                        val color = category.accentColor()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AppTheme.colors.surfaceContainer,
                            border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
                            modifier = Modifier.clickable {
                                onUiEvent(StemHomeUiEvent.OnClickCategory(category))
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(color.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = category.icon(),
                                        contentDescription = null,
                                        tint = color,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = category.displayName,
                                    style = AppTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = AppTheme.colors.text.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Explored Subjects (Offline-ready)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recently Explored",
                    style = AppTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.colors.text.primary,
                )
                if (uiState.recentSessions.isNotEmpty()) {
                    TextButton(onClick = { onUiEvent(StemHomeUiEvent.OnClickViewHistory) }) {
                        Text("See all", color = AppTheme.colors.primary)
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = AppTheme.colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (uiState.recentSessions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AppTheme.colors.surfaceContainer,
                    border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppTheme.colors.alternative),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                tint = AppTheme.colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Your science notebook is empty",
                                style = AppTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = "Everything you scan—along with study notes and quizzes—is saved on your device so you can review anytime, even offline.",
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.secondary,
                            )
                        }
                    }
                }
            }
        } else {
            items(uiState.recentSessions, key = { it.id }) { session ->
                RecentSessionCard(
                    session = session,
                    onClick = { onUiEvent(StemHomeUiEvent.OnClickSession(session.id)) },
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppTheme.colors.surfaceContainer,
        border = BorderStroke(1.dp, AppTheme.colors.outline.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = AppTheme.typography.h4,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.primary,
            )
            Text(
                text = label,
                style = AppTheme.typography.bodyExtraSmall,
                color = AppTheme.colors.text.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentSessionCard(
    session: StemSession,
    onClick: () -> Unit,
) {
    val categoryColor = session.category.accentColor()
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
                    .size(60.dp)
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
                verticalArrangement = Arrangement.spacedBy(3.dp),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = categoryColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = session.category.displayName,
                            color = categoryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    if (session.bestQuizScore != null && session.bestQuizTotal != null) {
                        Text(
                            text = "Quiz ${session.bestQuizScore}/${session.bestQuizTotal}",
                            fontSize = 11.sp,
                            color = AppTheme.colors.text.secondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AppTheme.colors.text.secondary,
            )
        }
    }
}
