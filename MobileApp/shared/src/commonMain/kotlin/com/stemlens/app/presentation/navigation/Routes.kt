package com.stemlens.app.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Every navigation destination in STEMLens.
 * `@SerialName` values are the wire format on disk — keep them stable.
 */
@Serializable
sealed interface ScreenRoute : NavKey

/** Marker for routes that root a top-level back stack (a tab in the bottom nav). */
@Serializable
sealed interface TopLevelScreenRoute : ScreenRoute

@Serializable
@SerialName("StemHome")
data object HomeScreenRoute : TopLevelScreenRoute

@Serializable
@SerialName("Explore")
data object ExploreScreenRoute : TopLevelScreenRoute

@Serializable
@SerialName("History")
data object HistoryScreenRoute : TopLevelScreenRoute

@Serializable
@SerialName("Settings")
data object SettingsScreenRoute : TopLevelScreenRoute

@Serializable
@SerialName("CameraScan")
data class CameraScanScreenRoute(val initialHint: String? = null) : ScreenRoute

@Serializable
@SerialName("LearningExperience")
data class LearningExperienceScreenRoute(val sessionId: String) : ScreenRoute

// Add new routes below — generate_screen.sh inserts here.
