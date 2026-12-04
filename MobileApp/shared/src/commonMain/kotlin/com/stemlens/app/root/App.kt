package com.stemlens.app.root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stemlens.app.designsystem.AllComponentsGallery
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.generated.resources.Res
import com.stemlens.app.generated.resources.stemlens_logo
import com.stemlens.app.presentation.navigation.AppNavigation
import com.stemlens.app.util.UiMessage
import com.stemlens.app.util.extensions.ObserveFlowAsEvent
import com.stemlens.app.util.logging.AppLogger
import com.stemlens.app.util.logging.logAppOpened
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

/** Root composable — the single entry point every platform (Android & iOS) renders. */
@Composable
fun App() {
    AppTheme {
        val isPreviewComponentsMode = false
        if (isPreviewComponentsMode) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AllComponentsGallery()
            }
        } else {
            AppScaffold()
        }
    }
}

@Composable
private fun AppScaffold() {
    val snackbarHostState = remember { SnackbarHostState() }
    var uiMessage by remember { mutableStateOf<UiMessage?>(null) }
    var showSplash by remember { mutableStateOf(true) }

    ObserveFlowAsEvent(AppGlobalUiState.uiMessageFlow) { uiMessage = it }
    LaunchedEffect(Unit) {
        AppLogger.logAppOpened()
        delay(1150L)
        showSplash = false
    }

    uiMessage?.value?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message = message)
            uiMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) {
            AppNavigation()
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)),
        ) {
            StemSplashOverlay()
        }
    }
}

@Composable
private fun StemSplashOverlay() {
    val logoScale = remember { Animatable(0.86f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        delay(180L)
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF10333F),
                        Color(0xFF0B1A22),
                        Color(0xFF071218),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.stemlens_logo),
                contentDescription = "STEMLens logo",
                modifier = Modifier
                    .size(136.dp)
                    .scale(logoScale.value),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "STEMLens",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.alpha(textAlpha.value),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "See science come alive",
                color = Color(0xFF8CDCE8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.alpha(textAlpha.value),
            )
        }
    }
}

/**
 * App-wide bus for one-off UI messages (snackbars). Lets any layer surface a transient message
 * without holding a screen reference — [AppScaffold] collects [uiMessageFlow] and shows it.
 */
object AppGlobalUiState {
    private val uiMessageChannel = Channel<UiMessage>(Channel.BUFFERED)
    val uiMessageFlow = uiMessageChannel.receiveAsFlow()

    fun showUiMessage(uiMessage: UiMessage) {
        uiMessageChannel.trySend(uiMessage)
    }
}
