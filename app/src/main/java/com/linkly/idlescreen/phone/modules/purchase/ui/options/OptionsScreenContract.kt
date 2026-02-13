package com.linkly.idlescreen.phone.modules.purchase.ui.options

import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.UiEffect
import com.linkly.idlescreen.phone.modules.purchase.ui.UiEvent
import com.linkly.idlescreen.phone.modules.purchase.ui.UiState

sealed class OptionsScreenUiEvent : UiEvent {
    data class Init(val options: Options) : OptionsScreenUiEvent()

    data object SetupUi : OptionsScreenUiEvent()

    data object OnBackButtonClicked : OptionsScreenUiEvent()
    data class OnItemClicked(
        val itemId: AppFeaturesAndOptions.TransactionType,
    ) : OptionsScreenUiEvent()
}

data class GridSection(
    val sectionTitle: String,
    val items: List<AppFeaturesAndOptions>,
)

sealed class OptionScreenUiState : UiState {
    data object Idle : OptionScreenUiState()

    data class Ready(
        val showTerminalBrickedDialog: Boolean = false,
        val sections: List<GridSection>,
    ) : OptionScreenUiState()
}

sealed class OptionsScreenUiEffect : UiEffect {
    data object NavigateBack : OptionsScreenUiEffect()

    // Requires for input of payment value.
    data class NavigateToPurchaseFlow(
        val destinationId: AppFeaturesAndOptions.TransactionType,
    ) : OptionsScreenUiEffect()

    data class PerformNonInputTransaction(
        val operationId: AppFeaturesAndOptions.TransactionType,
    ) : OptionsScreenUiEffect()
}
