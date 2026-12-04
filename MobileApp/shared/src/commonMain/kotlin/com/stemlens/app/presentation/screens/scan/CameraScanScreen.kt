package com.stemlens.app.presentation.screens.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.presentation.components.camera.CameraCaptureController
import com.stemlens.app.presentation.components.camera.NativeCameraViewfinder
import com.stemlens.app.util.file.absolutePathCommon
import com.stemlens.app.util.permissions.rememberCameraPermissionState
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CameraScanScreen(
    viewModel: CameraScanViewModel,
    onNavigateBack: () -> Unit,
    onSessionCreated: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.completedSessionId) {
        val sessionId = uiState.completedSessionId ?: return@LaunchedEffect
        viewModel.onNavigationHandled()
        onSessionCreated(sessionId)
    }

    CameraScanScreen(
        uiState = uiState,
        onUiEvent = viewModel::onUiEvent,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CameraScanScreen(
    uiState: CameraScanUiState,
    onUiEvent: (CameraScanUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cameraPermission = rememberCameraPermissionState()
    val cameraController = remember { CameraCaptureController() }

    val galleryPicker = rememberFilePickerLauncher(type = FileKitType.Image) { file ->
        if (file != null) {
            scope.launch {
                val path = file.absolutePathCommon()
                if (path.isNotBlank()) {
                    onUiEvent(CameraScanUiEvent.OnPhotoCaptured(path))
                }
            }
        }
    }

    LaunchedEffect(uiState.isFlashEnabled) {
        cameraController.setFlashEnabled(uiState.isFlashEnabled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14)),
    ) {
        when (val step = uiState.step) {
            ScanStep.Camera -> {
                if (cameraPermission.isGranted) {
                    NativeCameraViewfinder(
                        controller = cameraController,
                        modifier = Modifier.fillMaxSize(),
                        onImageCaptured = { onUiEvent(CameraScanUiEvent.OnPhotoCaptured(it)) },
                        onCameraError = { onUiEvent(CameraScanUiEvent.OnCameraError(it)) },
                    )
                    ScannerReticleOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    CameraPermissionPrompt(
                        onGrantPermission = { cameraPermission.request() },
                        onPickFromGallery = { galleryPicker.launch() },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0x990F172A),
                        shape = CircleShape,
                    ) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Surface(
                        color = Color(0x990F172A),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "Point at any STEM subject",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }

                    if (cameraPermission.isGranted) {
                        Surface(
                            color = Color(0x990F172A),
                            shape = CircleShape,
                        ) {
                            IconButton(onClick = { onUiEvent(CameraScanUiEvent.OnToggleFlash) }) {
                                Icon(
                                    imageVector = if (uiState.isFlashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                    contentDescription = "Toggle Flash",
                                    tint = if (uiState.isFlashEnabled) Color(0xFFFACC15) else Color.White,
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }

                // Bottom Capture Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 32.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0xB30F172A),
                        shape = CircleShape,
                        modifier = Modifier.size(54.dp),
                    ) {
                        IconButton(onClick = { galleryPicker.launch() }) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Import from Gallery",
                                tint = Color.White,
                            )
                        }
                    }

                    // Shutter Button
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38BDF8))
                            .clickable(enabled = cameraPermission.isGranted) {
                                cameraController.capturePhoto()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Capture photo",
                            tint = Color(0xFF082F49),
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Spacer(modifier = Modifier.size(54.dp))
                }
            }

            is ScanStep.Preview -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A1118)),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = step.imagePath,
                            contentDescription = "Captured photo preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp)),
                        )
                    }

                    Surface(
                        color = AppTheme.colors.surfaceContainer,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Ready to bring this subject to life?",
                                style = AppTheme.typography.h5,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                            OutlinedTextField(
                                value = uiState.userHint,
                                onValueChange = { onUiEvent(CameraScanUiEvent.OnHintChanged(it)) },
                                label = { Text("Optional hint (e.g. Human Heart, Plant Cell)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onUiEvent(CameraScanUiEvent.OnRetake) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("  Retake", maxLines = 1, softWrap = false)
                                }
                                Button(
                                    onClick = { onUiEvent(CameraScanUiEvent.OnAnalyze) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1.4f),
                                ) {
                                    Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("  Analyze Subject", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }

            is ScanStep.Analyzing -> {
                AsyncImage(
                    model = step.imagePath,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC070B14)),
                    contentAlignment = Alignment.Center,
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                        modifier = Modifier.padding(28.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            CircularProgressIndicator(color = AppTheme.colors.primary)
                            Text(
                                text = step.stage.label,
                                style = AppTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.text.primary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Identifying your subject and preparing its interactive guide…",
                                style = AppTheme.typography.bodyExtraSmall,
                                color = AppTheme.colors.text.secondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            is ScanStep.NeedsClarification -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Let's double-check this subject",
                                style = AppTheme.typography.h5,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = "STEMLens thinks this may be \"${step.identification.subjectName}\" (${(step.identification.confidence * 100).roundToInt()}% confidence).",
                                style = AppTheme.typography.bodyMedium,
                                color = AppTheme.colors.text.primary,
                            )
                            step.identification.uncertaintyNote?.let { note ->
                                Text(
                                    text = note,
                                    style = AppTheme.typography.bodySmall,
                                    color = AppTheme.colors.text.secondary,
                                )
                            }
                            if (step.identification.alternativeCandidates.isNotEmpty()) {
                                Text(
                                    text = "Or did you mean:",
                                    style = AppTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppTheme.colors.text.primary,
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    step.identification.alternativeCandidates.forEach { candidate ->
                                        AssistChip(
                                            onClick = {
                                                onUiEvent(CameraScanUiEvent.OnSelectAlternativeCandidate(candidate))
                                            },
                                            label = { Text(candidate) },
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onUiEvent(CameraScanUiEvent.OnRetake) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Retake")
                                }
                                Button(
                                    onClick = { onUiEvent(CameraScanUiEvent.OnProceedLowConfidence) },
                                    modifier = Modifier.weight(1.2f),
                                ) {
                                    Text("Explore Anyway")
                                }
                            }
                        }
                    }
                }
            }

            is ScanStep.Failed -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.surfaceContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = step.title,
                                style = AppTheme.typography.h5,
                                fontWeight = FontWeight.Bold,
                                color = AppTheme.colors.text.primary,
                            )
                            Text(
                                text = step.message,
                                style = AppTheme.typography.bodySmall,
                                color = AppTheme.colors.text.secondary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { galleryPicker.launch() },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Gallery")
                                }
                                Button(
                                    onClick = { onUiEvent(CameraScanUiEvent.OnRetake) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val boxSize = size.minDimension * 0.68f
        val left = (size.width - boxSize) / 2f
        val top = (size.height - boxSize) / 2f
        val right = left + boxSize
        val bottom = top + boxSize
        val scrim = Color(0x88070B14)

        // Dimmed scrim outside the capture guide box so framing is crystal clear
        drawRect(color = scrim, topLeft = Offset.Zero, size = Size(size.width, top))
        drawRect(color = scrim, topLeft = Offset(0f, bottom), size = Size(size.width, size.height - bottom))
        drawRect(color = scrim, topLeft = Offset(0f, top), size = Size(left, boxSize))
        drawRect(color = scrim, topLeft = Offset(right, top), size = Size(size.width - right, boxSize))

        val corner = 36.dp.toPx()
        val stroke = 3.5.dp.toPx()
        val color = Color(0xFF7DD3E8)

        // Top-left
        drawLine(color, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
        drawLine(color, Offset(left, top), Offset(left, top + corner), stroke, StrokeCap.Round)
        // Top-right
        drawLine(color, Offset(right, top), Offset(right - corner, top), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, top), Offset(right, top + corner), stroke, StrokeCap.Round)
        // Bottom-left
        drawLine(color, Offset(left, bottom), Offset(left + corner, bottom), stroke, StrokeCap.Round)
        drawLine(color, Offset(left, bottom), Offset(left, bottom - corner), stroke, StrokeCap.Round)
        // Bottom-right
        drawLine(color, Offset(right, bottom), Offset(right - corner, bottom), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right, bottom - corner), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CameraPermissionPrompt(
    onGrantPermission: () -> Unit,
    onPickFromGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.CameraAlt,
            contentDescription = null,
            tint = Color(0xFF38BDF8),
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Camera access needed",
            color = Color.White,
            style = AppTheme.typography.h4,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Allow camera access to scan STEM objects and textbook diagrams in real time, or pick an existing image from your gallery.",
            color = Color.White.copy(alpha = 0.8f),
            style = AppTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onGrantPermission, shape = RoundedCornerShape(14.dp)) {
            Text("Enable Camera")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(onClick = onPickFromGallery, shape = RoundedCornerShape(14.dp)) {
            Text("Import from Gallery", color = Color.White)
        }
    }
}
