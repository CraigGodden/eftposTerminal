package com.linkly.idlescreen.phone.modules.purchase.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.linkly.idlescreen.phone.modules.purchase.ui.icons.PurchaseIcons

enum class AppFeatureOptionId(
    val id: String,
) {
    PURCHASE("purchase"),
    REFUND("refund"),
    CASH_OUT("cashout"),
    MOTO_PURCHASE("purchase"),
    MOTO_REFUND("refund"),
    LOGON("logon"),

    // TODO get pa ids
    PRE_AUTH("preauth"),
    PRE_AUTH_CANCELLATION("preauth_cancel"),
    PRE_AUTH_COMPLETION("preauth_completion"),
    PRE_AUTH_ENQUIRY("preauth_enquiry"),
    PRE_AUTH_PARTIAL_COMPLETION("preauth_completion_partial"),
    PRE_AUTH_TOP_UP("preauth_topup"),
    PRE_AUTH_EXTENSION("preauth_extension"),
}

sealed class AppFeaturesAndOptions(
    val id: AppFeatureOptionId,
    val title: String,
    val icon: ImageVector,
) {
    sealed class TransactionType(
        id: AppFeatureOptionId,
        title: String,
        icon: ImageVector,
    ) : AppFeaturesAndOptions(id = id, title = title, icon = icon) {
        // For some unknown reason when we remove the filed dummy and make Purchase
        // as a data object then "Purchase" is not added to the transactionsItems below
        // and a null value is added which results in NPE. for now this is the temp solution.
        // ToDO: find out why this is happening
        data class Purchase(
            val dummy: Unit = Unit,
        ) : TransactionType(
                id = AppFeatureOptionId.PURCHASE,
                title = "Purchase",
                icon = PurchaseIcons.Purchase,
            )

        data object Refund : TransactionType(
            id = AppFeatureOptionId.REFUND,
            title = "Refund",
            icon = PurchaseIcons.Refund,
        )

        data object CashOut : TransactionType(
            id = AppFeatureOptionId.CASH_OUT,
            title = "Cash Out",
            icon = PurchaseIcons.CashOut,
        )

        data object MotoPurchase : TransactionType(
            id = AppFeatureOptionId.MOTO_PURCHASE,
            title = "MOTO Purchase",
            icon = PurchaseIcons.Moto,
        )

        data object MotoRefund : TransactionType(
            id = AppFeatureOptionId.MOTO_REFUND,
            title = "MOTO Refund",
            icon = PurchaseIcons.Moto,
        )

        data object PreAuth : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH,
            title = "Pre-Auth",
            icon = PurchaseIcons.PreAuth,
        )

        data object PreAuthCancellation : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_CANCELLATION,
            title = "Pre-Auth Cancel",
            icon = PurchaseIcons.PreAuthCancel,
        )

        data object PreAuthCompletion : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_COMPLETION,
            title = "Pre-Auth Completion",
            icon = PurchaseIcons.PreAuthComplete,
        )

        data object PreAuthEnquiry : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_ENQUIRY,
            title = "Pre-Auth Enquiry",
            icon = PurchaseIcons.PreAuthQuery,
        )

        data object PreAuthPartialCompletion : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_PARTIAL_COMPLETION,
            title = "Partial Completion",
            icon = PurchaseIcons.PreAuth, // Using PreAuth icon as placeholder
        )

        data object PreAuthTopUp : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_TOP_UP,
            title = "Pre-Auth Top-Up",
            icon = PurchaseIcons.PreAuth, // Using PreAuth icon as placeholder
        )

        data object PreAuthExtension : TransactionType(
            id = AppFeatureOptionId.PRE_AUTH_EXTENSION,
            title = "Pre-Auth Extension",
            icon = PurchaseIcons.PreAuth, // Using PreAuth icon as placeholder
        )
    }

    companion object {
        val transactionItems: List<TransactionType> =
            listOf(
                TransactionType.Refund,
                TransactionType.CashOut,
                TransactionType.MotoPurchase,
                TransactionType.MotoRefund,
                TransactionType.Purchase(),
                TransactionType.PreAuth,
                TransactionType.PreAuthCompletion,
                TransactionType.PreAuthPartialCompletion,
                TransactionType.PreAuthTopUp,
            )

        val nonInputTransactionType: List<TransactionType> =
            listOf(
                TransactionType.PreAuthEnquiry,
                TransactionType.PreAuthCancellation,
                TransactionType.PreAuthExtension,
            )

        fun getNonInputTransactionTypeFromId(id: AppFeatureOptionId): TransactionType? = nonInputTransactionType.find {
                it.id ==
                        id
            }

        fun isNonInputTransactionTypeFromId(id: AppFeatureOptionId): Boolean = nonInputTransactionType.find {
                it.id == id
            } != null


        fun getTransactionTypeFromId(id: AppFeatureOptionId): TransactionType? =
            transactionItems.find {
                it.id ==
                    id
            }

        fun isIdTransactionType(id: AppFeatureOptionId): Boolean =
            transactionItems.find {
                it.id == id
            } != null
    }
}
