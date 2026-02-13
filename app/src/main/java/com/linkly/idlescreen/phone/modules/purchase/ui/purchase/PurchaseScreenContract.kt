package com.linkly.idlescreen.phone.modules.purchase.ui.purchase

import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.UiEffect
import com.linkly.idlescreen.phone.modules.purchase.ui.UiEvent
import com.linkly.idlescreen.phone.modules.purchase.ui.UiState
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.toCurrencyFromCentsGrouped
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.PendingSign
import java.math.BigDecimal

sealed class PurchaseScreenUIEvent : UiEvent {
    data class Init(
        val configuration: AmountScreenConfiguration
    ) : PurchaseScreenUIEvent()

    data class SetUpUi(
        val transactionFeature: AppFeaturesAndOptions,
    ) : PurchaseScreenUIEvent()

    data object OnCancelButtonClicked : PurchaseScreenUIEvent()

    data object OnBackButtonClicked : PurchaseScreenUIEvent()

    data object OnChargeButtonClicked : PurchaseScreenUIEvent()

    data object OnDismissInfoDialog : PurchaseScreenUIEvent()

    data class OnAmountUpdated(
        val amount: String,
        val keyPressed: PinPadKey,
    ) : PurchaseScreenUIEvent()

    data class OnCashOutToggled(
        val toggleState: Boolean,
    ) : PurchaseScreenUIEvent()

    data class OnPinPadModeChanged(
        val pinMode: KeypadMode,
        val displayExpression: String,
        val actualAmount: BigDecimal,
    ) : PurchaseScreenUIEvent()

    data object ResetSate : PurchaseScreenUIEvent()

    data class OnMailOrderToggled(
        val mailOrderSelected: Boolean,
    ) : PurchaseScreenUIEvent()
}

enum class MotoState {
    TelephoneEnabled,
    MailOrderEnabled,
    BothEnabled,
}

data class PurchaseScreenState(
    // states and features
    val transactionFeature: AppFeaturesAndOptions = AppFeaturesAndOptions.TransactionType.Purchase(),
    val isCalculatorEnabled: Boolean = true,
    val keypadMode: KeypadMode = KeypadMode.PinPad,
    val cashoutPreviousPadMode: KeypadMode = KeypadMode.PinPad,
    val isCashoutSet: CashoutState = CashoutState.NotSet,
    val motoState: MotoState = MotoState.BothEnabled,
    val mailOrderSelected: Boolean = true,
    // Pinpad
    val pinPadDisplayExpression: String = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
    val pinPadAmount: BigDecimal = BigDecimal.ZERO,
    // Cashout
    val previousAmountDisplayExpression: String = "",
    val cashoutAmount: BigDecimal = BigDecimal.ZERO,
    val previousAmount: BigDecimal = BigDecimal.ZERO,
    // Calculator
    val entryCalculatorDisplayExpression: String = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
    val totalCalculatorAmount: BigDecimal = BigDecimal.ZERO, // This is used in pin-pad and total amount of calculator
    val totalCalculatorDisplayExpression: String = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
    val pendingSign: PendingSign = PendingSign.PLUS,
    val entryCalculatorRawExpression: String = "", // what user is typing now
    // Other
    val infoDialogPayload: InfoDialogPayload? = null,
)

data class InfoDialogPayload(
    val title: String,
    val message: String,
)

sealed class PurchaseScreenUIState : UiState {
    data class Ready(
        val state: PurchaseScreenState = PurchaseScreenState(),
    ) : PurchaseScreenUIState()
}

sealed class PurchaseScreenUIEffect : UiEffect {
/*    data class SubmitChargeAmount(
        val amount: Double?,
        val cashOutOn: Boolean,
    ) : PurchaseScreenUIEffect()*/

    data class PerformTransaction(
        val amount: Long,
        val amountCashout: Long?,
        val transactionType: AppFeaturesAndOptions.TransactionType,
    ) : PurchaseScreenUIEffect()

    data object NavigateBack : PurchaseScreenUIEffect()
}
