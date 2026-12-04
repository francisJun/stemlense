package com.stemlens.app.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.stemlens.app.designsystem.theme.AppTheme
import com.stemlens.app.presentation.screens.explore.ExploreScreen
import com.stemlens.app.presentation.screens.explore.ExploreViewModel
import com.stemlens.app.presentation.screens.history.HistoryScreen
import com.stemlens.app.presentation.screens.history.HistoryViewModel
import com.stemlens.app.presentation.screens.learning.LearningExperienceScreen
import com.stemlens.app.presentation.screens.learning.LearningExperienceViewModel
import com.stemlens.app.presentation.screens.scan.CameraScanScreen
import com.stemlens.app.presentation.screens.scan.CameraScanViewModel
import com.stemlens.app.presentation.screens.settings.SettingsScreen
import com.stemlens.app.presentation.screens.settings.SettingsViewModel
import com.stemlens.app.presentation.screens.stemhome.StemHomeScreen
import com.stemlens.app.presentation.screens.stemhome.StemHomeViewModel
import com.stemlens.app.util.extensions.isKeyboardOpen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Access the [Navigator] from any screen without threading it through every composable. */
val LocalNavigator = compositionLocalOf<Navigator> { error("No Navigator provided") }

private val noAnimationTransition = EnterTransition.None togetherWith ExitTransition.None
private val noAnimationMetadata =
    NavDisplay.transitionSpec { noAnimationTransition } +
        NavDisplay.popTransitionSpec { noAnimationTransition } +
        NavDisplay.predictivePopTransitionSpec { noAnimationTransition }

private data class StemNavTab(
    val route: TopLevelScreenRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_LEVEL_TABS = listOf(
    StemNavTab(HomeScreenRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    StemNavTab(ExploreScreenRoute, "Explore", Icons.Rounded.Explore, Icons.Outlined.Explore),
    StemNavTab(HistoryScreenRoute, "History", Icons.Rounded.History, Icons.Outlined.History),
    StemNavTab(SettingsScreenRoute, "Settings", Icons.Rounded.Tune, Icons.Outlined.Tune),
)

private val TOP_LEVEL_ROUTE_SET: Set<TopLevelScreenRoute> = TOP_LEVEL_TABS.map { it.route }.toSet()

@Composable
fun AppNavigation() {
    val navigationState = rememberNavigationState(
        startRoute = HomeScreenRoute,
        topLevelRoutes = TOP_LEVEL_ROUTE_SET,
        primaryTopLevelRoute = HomeScreenRoute,
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }
    val entryProvider = remember(navigator) { entryProvider { screens(navigator) } }

    val isAtRoot = navigationState.currentBackstack.size <= 1
    val activeTopLevel = navigationState.topLevelRoute
    val isBottomNavVisible = isAtRoot && activeTopLevel != null && !isKeyboardOpen()

    CompositionLocalProvider(LocalNavigator provides navigator) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                NavDisplay(
                    entries = navigationState.toDecoratedEntries(entryProvider),
                    onBack = { navigator.goBack() },
                )
            }
            AnimatedVisibility(isBottomNavVisible, enter = fadeIn(snap()), exit = fadeOut(snap())) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = AppTheme.colors.outline.copy(alpha = 0.6f),
                    )
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppTheme.colors.bottomNav.background,
                        tonalElevation = 0.dp,
                    ) {
                        TOP_LEVEL_TABS.forEach { tab ->
                            val selected = activeTopLevel == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigator.navigate(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AppTheme.colors.primary,
                                    selectedTextColor = AppTheme.colors.primary,
                                    indicatorColor = AppTheme.colors.alternative,
                                    unselectedIconColor = AppTheme.colors.bottomNav.unselectedTextIcon,
                                    unselectedTextColor = AppTheme.colors.bottomNav.unselectedTextIcon,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun EntryProviderScope<ScreenRoute>.screens(navigator: Navigator) {
    entry<HomeScreenRoute>(metadata = noAnimationMetadata) {
        val viewModel = koinViewModel<StemHomeViewModel>()
        StemHomeScreen(
            viewModel = viewModel,
            onNavigateToScan = { navigator.navigate(CameraScanScreenRoute()) },
            onNavigateToSession = { sessionId ->
                navigator.navigate(LearningExperienceScreenRoute(sessionId = sessionId))
            },
            onNavigateToExplore = { navigator.navigate(ExploreScreenRoute) },
            onNavigateToHistory = { navigator.navigate(HistoryScreenRoute) },
        )
    }

    entry<ExploreScreenRoute>(metadata = noAnimationMetadata) {
        val viewModel = koinViewModel<ExploreViewModel>()
        ExploreScreen(
            viewModel = viewModel,
            onNavigateToScan = { navigator.navigate(CameraScanScreenRoute()) },
            onNavigateToSession = { sessionId ->
                navigator.navigate(LearningExperienceScreenRoute(sessionId = sessionId))
            },
        )
    }

    entry<HistoryScreenRoute>(metadata = noAnimationMetadata) {
        val viewModel = koinViewModel<HistoryViewModel>()
        HistoryScreen(
            viewModel = viewModel,
            onNavigateToSession = { sessionId ->
                navigator.navigate(LearningExperienceScreenRoute(sessionId = sessionId))
            },
            onNavigateToScan = { navigator.navigate(CameraScanScreenRoute()) },
        )
    }

    entry<SettingsScreenRoute>(metadata = noAnimationMetadata) {
        val viewModel = koinViewModel<SettingsViewModel>()
        SettingsScreen(viewModel = viewModel)
    }

    entry<CameraScanScreenRoute> { key ->
        val viewModel = koinViewModel<CameraScanViewModel>(
            parameters = { parametersOf(key.initialHint) },
        )
        CameraScanScreen(
            viewModel = viewModel,
            onNavigateBack = { navigator.goBack() },
            onSessionCreated = { sessionId ->
                navigator.replace(LearningExperienceScreenRoute(sessionId = sessionId))
            },
        )
    }

    entry<LearningExperienceScreenRoute> { key ->
        val viewModel = koinViewModel<LearningExperienceViewModel>(
            parameters = { parametersOf(key.sessionId) },
        )
        LearningExperienceScreen(
            viewModel = viewModel,
            onNavigateBack = { navigator.goBack() },
        )
    }

    // Add new screen entries below — generate_screen.sh inserts here.
}
