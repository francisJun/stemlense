package com.stemlens.app.presentation.screens.account

import com.stemlens.app.designsystem.components.SettingsItemUiState
import com.stemlens.app.designsystem.generated.resources.UiRes
import com.stemlens.app.designsystem.generated.resources.ic_settings_item_logout
import com.stemlens.app.designsystem.generated.resources.ic_settings_item_subscriptions
import com.stemlens.app.designsystem.generated.resources.ic_settings_item_support_legal
import com.stemlens.app.domain.model.User
import com.stemlens.app.generated.resources.Res
import com.stemlens.app.generated.resources.help_and_support
import com.stemlens.app.generated.resources.logout
import com.stemlens.app.generated.resources.subscriptions

data class AccountUiState(
    val settingsItemList: List<SettingsItemUiState> = listOf(
        SettingsItemUiState(
            startIcon = UiRes.drawable.ic_settings_item_subscriptions,
            textRes = Res.string.subscriptions,
        ),

        SettingsItemUiState(
            startIcon = UiRes.drawable.ic_settings_item_support_legal,
            textRes = Res.string.help_and_support,
        ),

        SettingsItemUiState(
            startIcon = UiRes.drawable.ic_settings_item_logout,
            textRes = Res.string.logout,
            showEndIcon = false,
        ),
    ),
    val user: User? = null,
    val isLogoutDialogVisible: Boolean = false,
    val showUpgradePremiumBanner: Boolean = false,
)

sealed interface AccountUiEvent {
    data class OnSettingsItemClick(val item: SettingsItemUiState) : AccountUiEvent
    data object OnLogoutConfirmClick : AccountUiEvent
    data object OnLogoutDialogDismiss : AccountUiEvent
    data object OnClickUpgradePremium : AccountUiEvent
    data object OnClickSignIn : AccountUiEvent
    data object OnClickProfile : AccountUiEvent
}
