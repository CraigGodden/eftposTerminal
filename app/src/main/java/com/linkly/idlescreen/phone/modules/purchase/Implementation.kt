package com.linkly.idlescreen.phone.modules.purchase

import com.linkly.companion.api.MotoType
import com.linkly.companion.api.ReceiptMode
import com.linkly.companion.api.TransactionRequest
import com.linkly.companion.api.common.POS
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.Action
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.PaymentSelectionScreen
import com.linkly.idlescreen.phone.modules.purchase.ui.TransactionScreen
import com.linkly.idlescreen.phone.modules.purchase.ui.options.Options
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.AmountScreenConfiguration
import com.linkly.idlescreen.phone.plugin.PluginManager.payCfg
import java.util.UUID


class Purchase: BaseModule() {

    override val manifest: ModuleManifestInterface = PurchaseManifest()

    private var repeat_sale  = true

    private var returnToIdleTimeout = 60


    override fun onPayAppReturn(transRec: TransRec) {

        // test. to allow a Module like Split Bill to keep going.
        debug("Purchase.onAppReturn")
        // Idle screen pay app return.

        returnToIdleTimeout = getConfigVar("returnToIdleTimeout", 10)
/*
        if (!repeat_sale) return

        repeat_sale = false;

        appCallbacksApplication.injectPosRequest(buildTxnRequest(9988, false))*/
    }


    // Generate reference
    fun generateReferenceRan(): String {
        return "INV-" + (0..999999).random()
    }

    private fun buildTxnRequest(amount: Long, amountCash: Long?, transactionType: AppFeaturesAndOptions.TransactionType): TransactionRequest {
        return TransactionRequest(
            linklyId = "",
            cloudToken = "",
            sessionId = UUID.randomUUID().toString(),
            asyncMode = true,
            printAsEvent = false,
            receiptMode = "${ReceiptMode.RECEIPT_MODE_TERMINAL}, ${ReceiptMode.RECEIPT_MODE_TEXT}",
            merchant = null,
            application = null,
            pos = POS(),
            txnType = transactionType.id.id,
            motoType = when (transactionType) {
                is AppFeaturesAndOptions.TransactionType.MotoPurchase -> MotoType.MAIL_ORDER
                is AppFeaturesAndOptions.TransactionType.MotoRefund -> MotoType.TELEPHONE_ORDER
                else -> null
            },
            amount = amount,            // $10.00
            amountCash = amountCash,
            amountShipping = 0L,
            amountDiscount = 0L,
            amountSurchargeable = 10_00L,
            amountTippable = 10_00L,
            txnRef = generateReferenceRan(),
            rrn = null,
            enableTip = true,
            amountTip = null,           // let terminal run tip flow
            approvalCode = null,
            language = "en",
            basket = null,          // or null / a filled Basket instance
            cardData = null,
            cardSource = null,
            cvv = null,
            currencyCode = "AUD"
        )
    }


    fun getConfig(): AmountScreenConfiguration = AmountScreenConfiguration(
        cashout = true,
        returnToIdleTime = getConfigVar("returnToIdleTimeout", 10),
        calculatorEnabled = false,
        supportsMailOrder = false,
        supportsTelephoneOrder = false,
        supportsCashout = false,
        supportsPurchaseWithCashback = false,
        requestType = AppFeaturesAndOptions.TransactionType.Purchase(),
        maxCashoutAmount =  payCfg.cashoutLimitCents.toLong(),
        maxRefundAmount = payCfg.maxRefundLimit.toLong(),
        maxSaleAmount =payCfg.saleLimitCents.toLong(),
    )


    // Launch a transaction.
    private fun launchPurchaseScreen() {
        launchScreen { modifier, onExit ->
            TransactionScreen(
                txnType = AppFeaturesAndOptions.TransactionType.Purchase(),
                amountScreenConfigurationRequest = getConfig(),
                onExit = onExit,
                onPerformTransaction = ::performTransactionRequest
            )
        }
    }

    fun performTransactionRequest(amount: Long, amountCash: Long, transactionType: AppFeaturesAndOptions.TransactionType) {
        doMPOS2Request(buildTxnRequest(amount, amountCash, transactionType))
    }


    fun getOptions() = Options(
        supportsPurchase = payCfg.isPurchase,
        supportsRefund = payCfg.isRefund,
        supportsCashout = payCfg.isCashout,
        supportsMailOrder = payCfg.isMailOrder,
        supportsTelephoneOrder = payCfg.isTelephone,
        supportsPreAuth = payCfg.isPreauth,
        supportsPreAuthCompletion = payCfg.isPreAuthCompletion,
        supportsPreAuthCancel = payCfg.isPreAuthCancellation,
        supportsPreAuthEnquiry = payCfg.isPreauth,
        supportsPreAuthPartialCompletion = payCfg.isPartialCompletion,
        supportsPreAuthExtension = payCfg.isPreAuthExtension,
        supportsPreAuthTopUp = payCfg.isPreAuthTopup,
        returnToIdleTimeout = getConfigVar("returnToIdleTimeout", 10),
    )


    fun launchPaymentSelectionScreen() {
        launchScreen { modifier, onExit ->
            PaymentSelectionScreen(
                modifier = modifier,
                options = getOptions(),
                configuration = getConfig(),
                onExit = onExit,
                onPerformTransaction = ::performTransactionRequest
            )
        }
    }

    override fun onLaunchScreen(action: Action) {
        when(action.reason) {
            manifest.launchableScreens[0].id -> {
                launchPurchaseScreen()
            }
            manifest.launchableScreens[1].id -> {
                // This is just for testing. In a real app, the Split Bill screen would be a separate launchable screen.
                launchPaymentSelectionScreen()
            }
        }
    }
}
