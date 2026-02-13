package com.linkly.idlescreen.phone.modules.purchase.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.modules.purchase.ui.options.Options
import com.linkly.idlescreen.phone.modules.purchase.ui.options.OptionsScreen
import com.linkly.idlescreen.phone.modules.purchase.ui.options.OptionsScreenUiEvent
import com.linkly.idlescreen.phone.modules.purchase.ui.options.OptionsViewModel
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.AmountScreenConfiguration
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.PurchaseScreen
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.PurchaseScreenUIEvent
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.PurchaseViewModel
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.manualViewModel
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.rememberResourceProvider

// Our entry point composable.


@Composable
fun TransactionScreen(txnType: AppFeaturesAndOptions.TransactionType, amountScreenConfigurationRequest: AmountScreenConfiguration, onExit: (Boolean) -> Unit,
                      onPerformTransaction: (amount: Long, amountCashout: Long, transactionType: AppFeaturesAndOptions.TransactionType) -> Unit
) {

    val resourceProvider = rememberResourceProvider()

    val viewModel: PurchaseViewModel = manualViewModel {
        PurchaseViewModel(
            resourceProvider = resourceProvider,
        )
    }

    viewModel.setEvent(PurchaseScreenUIEvent.Init(amountScreenConfigurationRequest))

    PurchaseScreen(
        transactionFeature = txnType,
        viewModel = viewModel,
        onPerformTransaction = onPerformTransaction,
        onBackButtonClicked = {onExit(true)},
    )
}


/**
 * Goes to the options screen first then navigates to the input transaction screen.
 *
 * Rather than overly complicating compose 3 nav, just use a boolean and override on the on back logic.
 */
@Composable
fun PaymentSelectionScreen(
    modifier: Modifier,
    options: Options,
    configuration: AmountScreenConfiguration,
    onExit: (Boolean) -> Unit,
    onPerformTransaction: (amount: Long, amountCashout: Long, transactionType: AppFeaturesAndOptions.TransactionType) -> Unit
) {

    var showOptionsScreen by remember{ mutableStateOf(true)}
    var selectedTransactionType by remember { mutableStateOf<AppFeaturesAndOptions.TransactionType>(
        AppFeaturesAndOptions.TransactionType.Purchase()) }

    val resourceProvider = rememberResourceProvider()

    val viewModel: OptionsViewModel = manualViewModel {
        OptionsViewModel(resourceProvider = resourceProvider)
    }

    viewModel.setEvent(OptionsScreenUiEvent.Init(options))

    if(showOptionsScreen) {
        OptionsScreen(
            viewModel = viewModel,
            onBackButtonClicked = { onExit(true) },
            onNavigateToPurchaseFlow = { txn ->
                selectedTransactionType = txn
                showOptionsScreen = false
            },
            performNonInputTransaction = { txnType ->
                onPerformTransaction(0L, 0L, txnType)
            },
        )
    } else {
        TransactionScreen(
            txnType = selectedTransactionType,
            amountScreenConfigurationRequest = configuration,
            onExit = { showOptionsScreen = true },
            onPerformTransaction = onPerformTransaction
        )
    }
}