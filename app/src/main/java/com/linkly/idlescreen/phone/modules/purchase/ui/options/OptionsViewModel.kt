package com.linkly.idlescreen.phone.modules.purchase.ui.options

import androidx.lifecycle.viewModelScope
import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.BaseViewModel
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.AppResourceProvider
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.time.Duration.Companion.seconds

data class Options(
    val supportsPurchase: Boolean,
    val supportsRefund: Boolean,
    val supportsCashout: Boolean,
    val supportsMailOrder: Boolean,
    val supportsTelephoneOrder: Boolean,
    val supportsPreAuth: Boolean,
    val supportsPreAuthCompletion: Boolean,
    val supportsPreAuthCancel: Boolean,
    val supportsPreAuthEnquiry: Boolean,
    val supportsPreAuthPartialCompletion: Boolean,
    val supportsPreAuthExtension: Boolean,
    val supportsPreAuthTopUp: Boolean,
    val returnToIdleTimeout: Int
)


class OptionsViewModel(
    private val resourceProvider: AppResourceProvider,
) : BaseViewModel<OptionScreenUiState, OptionsScreenUiEvent, OptionsScreenUiEffect>() {
    private lateinit var configuration: Options

    override fun createInitialState(): OptionScreenUiState = OptionScreenUiState.Idle

    override fun handleEvent(event: OptionsScreenUiEvent) {
        when (event) {
            is OptionsScreenUiEvent.Init -> {
                configuration = event.options
                _timeout.value = configuration.returnToIdleTimeout.seconds

                idleTimeout(
                    timeout = timeout,
                    startArmed = true,
                    fireOnce = true,
                ).onEach {
                    setEffect {
                        OptionsScreenUiEffect.NavigateBack
                    }
                }.launchIn(viewModelScope)

                setState { createInitLayout() }
            }
            is OptionsScreenUiEvent.SetupUi -> {
                setState { createInitLayout() }
            }
            is OptionsScreenUiEvent.OnBackButtonClicked -> {
                setEffect { OptionsScreenUiEffect.NavigateBack }
            }
            is OptionsScreenUiEvent.OnItemClicked -> {
                // If its a transaction action go to the appropriate purchase flow
                // Otherwise if user clicked on terminal operation perform the appropriate task.
                if (AppFeaturesAndOptions.isIdTransactionType(id = event.itemId.id)) {
                    setEffect { OptionsScreenUiEffect.NavigateToPurchaseFlow(destinationId = event.itemId) }
                } else if (AppFeaturesAndOptions.isNonInputTransactionTypeFromId(id = event.itemId.id)) {
                    setEffect {
                        OptionsScreenUiEffect.PerformNonInputTransaction(operationId = event.itemId)
                    }
                }
            }
        }
    }

    /**
     * This function would later be modified to accept or fetch the front app config file so that we can tailor the
     * items being shown in the grid based on the users preferences. For now it just populates based on the general
     * Figma designs.
     */
    fun createInitLayout(): OptionScreenUiState {
        val standardTxnTypes =

                buildList {
                    if (configuration.supportsPurchase) {
                        add(AppFeaturesAndOptions.TransactionType.Purchase())
                    }
                    if (configuration.supportsRefund) {
                        add(AppFeaturesAndOptions.TransactionType.Refund)
                    }
                    if (configuration.supportsCashout) {
                        add(AppFeaturesAndOptions.TransactionType.CashOut)
                    }
                }

        val motoTxnTypes =
                buildList {
                    if (configuration.supportsMailOrder || configuration.supportsTelephoneOrder) {
                        add(AppFeaturesAndOptions.TransactionType.MotoPurchase)
                        if (configuration.supportsRefund) {
                            add(AppFeaturesAndOptions.TransactionType.MotoRefund)
                        }
                    }
                }

        val preAuthTxnTypes =
                buildList {
                    if (configuration.supportsPreAuth) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuth)
                    }
                    if (configuration.supportsPreAuthCompletion) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthCompletion)
                    }
                    if (configuration.supportsPreAuthCancel) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthCancellation)
                    }
                    if (configuration.supportsPreAuthEnquiry) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthEnquiry)
                    }
                    if (configuration.supportsPreAuthPartialCompletion) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthPartialCompletion)
                    }
                    if (configuration.supportsPreAuthExtension) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthExtension)
                    }
                    if (configuration.supportsPreAuthTopUp) {
                        add(AppFeaturesAndOptions.TransactionType.PreAuthTopUp)
                    }
                }

        val gridOptions =
            buildList {
                if (standardTxnTypes.isNotEmpty()) {
                    add(
                        GridSection(
                            sectionTitle = "Standard Transactions",
                            /*                                resourceProvider.getString(
                                                                R.string.options_screen_transactions_section_title,
                                                            ),*/
                            items = standardTxnTypes,
                        ),
                    )
                }
                if (motoTxnTypes.isNotEmpty()) {
                    add(
                        GridSection(
                            sectionTitle = "MOTO Transactions",
                            /*                                resourceProvider.getString(
                                                                R.string.options_screen_moto_section_title,
                                                            ),*/
                            items = motoTxnTypes,
                        ),
                    )
                }

                if (preAuthTxnTypes.isNotEmpty()) {
                    add(
                        GridSection(
                            sectionTitle = "Pre-Auth",
                            /*resourceProvider.getString(
                                R.string.options_screen_pre_auth_section_title,
                            )*/
                            items = preAuthTxnTypes,
                        ),
                    )
                }
            }

        return OptionScreenUiState.Ready(
            sections = gridOptions,
        )
    }
}
