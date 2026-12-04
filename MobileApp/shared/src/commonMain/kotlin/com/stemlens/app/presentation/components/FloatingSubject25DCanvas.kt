package com.stemlens.app.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.stemlens.app.data.source.local.PreScannedSubject
import kotlinx.coroutines.launch

/**
 * Unobstructed interactive 2.5D floating visual stage with **audio-synced talking motion**:
 * - When idle: poised with subtle float and touch-drag 3D perspective tilt.
 * - When speaking: reacts directly to real-time [speechLevel] (0f..1f) from TTS word/syllable
 *   cadence or WAV RMS amplitude—producing expressive talking squash-and-stretch, slight forward
 *   nodding/lift on stressed syllables, reactive aura glow, and live equalizer bars that settle
 *   naturally during pauses.
 */
@Composable
fun FloatingSubject25DCanvas(
    originalImagePath: String,
    cutoutImagePath: String?,
    hasSegmentationCutout: Boolean,
    accentColor: Color,
    isSpeaking: Boolean,
    speechLevel: Float = 0f,
    isThinking: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density

    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "stem25d")

    val hoverPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hover",
    )

    val idleSway by infiniteTransition.animateFloat(
        initialValue = -2.0f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sway",
    )

    // Smooth spring tracking real-time audio/syllable amplitude (settles to 0f on pauses & silence)
    val activeSpeechLevel by animateFloatAsState(
        targetValue = if (isSpeaking) speechLevel.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "speechLevel",
    )

    val motionSpeech = if (reducedMotion) 0f else activeSpeechLevel
    val effectiveHoverDp = if (reducedMotion) 0f else (hoverPhase * 4.5f) - (motionSpeech * 6.5f)
    val effectiveSwayY = if (reducedMotion) 0f else idleSway
    val effectiveRotationY = (tiltY.value + effectiveSwayY).coerceIn(-18f, 18f)
    // Subtle forward conversational nod synced to stressed syllables
    val effectiveRotationX = (tiltX.value - (motionSpeech * 6.0f)).coerceIn(-16f, 16f)

    val isBundledStudioSpecimen = originalImagePath.startsWith(PreScannedSubject.BUNDLED_IMAGE_PREFIX)
    val originalModel = resolveStemImageModel(originalImagePath)
    val cutoutModel = resolveStemImageModel(cutoutImagePath)

    Box(
        modifier = modifier
            .background(Color(0xFF132229))
            .pointerInput(reducedMotion) {
                if (reducedMotion) return@pointerInput
                detectDragGestures(
                    onDragEnd = {
                        scope.launch { tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
                        scope.launch { tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
                    },
                    onDragCancel = {
                        scope.launch { tiltX.animateTo(0f) }
                        scope.launch { tiltY.animateTo(0f) }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            tiltY.snapTo((tiltY.value + dragAmount.x * 0.08f).coerceIn(-18f, 18f))
                            tiltX.snapTo((tiltX.value - dragAmount.y * 0.08f).coerceIn(-14f, 14f))
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Layer 1: Backdrop
        if (!isBundledStudioSpecimen) {
            AsyncImage(
                model = originalModel,
                contentDescription = "Captured scene background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.12f)
                    .graphicsLayer {
                        translationX = -effectiveRotationY * 1.4f
                        translationY = effectiveRotationX * 1.4f
                    }
                    .blur(radius = if (hasSegmentationCutout) 6.dp else 14.dp)
                    .alpha(if (hasSegmentationCutout) 0.50f else 0.35f),
            )
        }

        // Subtle atmospheric lab-stage radial lighting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.12f + (activeSpeechLevel * 0.14f)),
                            Color(0x55132229),
                            Color(0xCC0D181E),
                        ),
                    ),
                ),
        )

        // Audio-reactive voice aura (expands and brightens strictly in sync with spoken syllables)
        if (activeSpeechLevel > 0.03f || isThinking) {
            Canvas(modifier = Modifier.size(216.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.27f
                if (activeSpeechLevel > 0.03f) {
                    val innerRadius = baseRadius + size.minDimension * 0.12f * activeSpeechLevel
                    val outerRadius = baseRadius + size.minDimension * 0.22f * activeSpeechLevel
                    drawCircle(
                        color = accentColor.copy(alpha = 0.26f * activeSpeechLevel),
                        radius = innerRadius,
                        center = center,
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f * activeSpeechLevel),
                        radius = outerRadius,
                        center = center,
                    )
                } else if (isThinking) {
                    drawCircle(
                        color = Color(0xFF7DD3E8).copy(alpha = 0.18f),
                        radius = baseRadius * 1.15f,
                        center = center,
                    )
                }
            }
        }

        // Layer 2: Dynamic hover & speech-synced drop shadow
        val shadowScale = if (reducedMotion) 1f else (1f - (hoverPhase * 0.06f) - (motionSpeech * 0.08f))
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp)
                .width(128.dp)
                .height(18.dp)
                .graphicsLayer {
                    scaleX = shadowScale
                    scaleY = shadowScale
                    translationX = effectiveRotationY * 1.4f
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )

        // Layer 3: Floating subject with organic talking squash-and-stretch synced to audio
        val subjectModifier = Modifier
            .padding(top = 6.dp, bottom = 36.dp)
            .graphicsLayer {
                translationY = effectiveHoverDp * density
                rotationX = effectiveRotationX
                rotationY = effectiveRotationY
                cameraDistance = 12f * density
                scaleX = 1f + (motionSpeech * 0.045f)
                scaleY = 1f + (motionSpeech * 0.068f)
            }

        when {
            hasSegmentationCutout && cutoutModel != null -> {
                AsyncImage(
                    model = cutoutModel,
                    contentDescription = "Floating isolated STEM subject",
                    contentScale = ContentScale.Fit,
                    modifier = subjectModifier
                        .fillMaxWidth(0.72f)
                        .height(185.dp),
                )
            }

            isBundledStudioSpecimen -> {
                Box(
                    modifier = subjectModifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0E1A20))
                        .border(
                            width = 1.dp,
                            color = accentColor.copy(alpha = 0.35f + (activeSpeechLevel * 0.45f)),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = originalModel,
                        contentDescription = "Interactive STEM object",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            else -> {
                Box(
                    modifier = subjectModifier
                        .size(168.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(
                            width = 1.5.dp,
                            color = Color.White.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(22.dp),
                        ),
                ) {
                    AsyncImage(
                        model = originalModel,
                        contentDescription = "Scanned STEM subject",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Compact bottom status pill with real audio-synced equalizer bars
        Surface(
            color = Color(0x990A1318),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when {
                    isSpeaking -> {
                        AudioReactiveEqualizerBars(color = accentColor, level = activeSpeechLevel)
                        Text(
                            text = "Speaking",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    isThinking -> {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7DD3E8)),
                        )
                        Text(
                            text = "Thinking…",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    else -> {
                        Text(
                            text = "Drag to tilt",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioReactiveEqualizerBars(color: Color, level: Float) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(14.dp),
    ) {
        val weights = listOf(0.55f, 0.85f, 1.0f, 0.80f, 0.50f)
        weights.forEach { weight ->
            val barHeight = (3f + (level * weight * 11f)).dp
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}
