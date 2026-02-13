package com.linkly.idlescreen.phone.modules.purchase.ui.purchase

import androidx.lifecycle.viewModelScope
import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.BaseViewModel
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.EntryParser
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.PendingSign
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.applyEntryToTotal
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.formatEntryLiveDraft
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.lexEntry
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.tapecalculator.parseEntryDraft
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.AppResourceProvider
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.exceedsAmountLimit
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.nextAmountCentsAfterDigit
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.normalizeForCommit
import com.linkly.idlescreen.phone.modules.purchase.ui.utils.toCurrencyFromCentsGrouped
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.math.BigDecimal
import kotlin.time.Duration.Companion.seconds


data class AmountScreenConfiguration(
    val cashout: Boolean = true,
    val keyboard: String = "pinpad",
    val products: Boolean = false,
    val returnToIdleTime: Int = 60,
    val calculatorEnabled: Boolean = true,
    val supportsMailOrder: Boolean = false,
    val supportsTelephoneOrder: Boolean = false,
    val supportsCashout: Boolean = false,
    val supportsPurchaseWithCashback: Boolean = false,
    val requestType: AppFeaturesAndOptions.TransactionType = AppFeaturesAndOptions.TransactionType.Purchase(),
    val maxCashoutAmount: Long,
    val maxRefundAmount: Long,
    val maxSaleAmount: Long,
)

class PurchaseViewModel(
    private val resourceProvider: AppResourceProvider,
) : BaseViewModel<PurchaseScreenUIState, PurchaseScreenUIEvent, PurchaseScreenUIEffect>() {
    override fun createInitialState(): PurchaseScreenUIState = PurchaseScreenUIState.Ready()
/*

    private val userActivity = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
    private val timerEnabled = MutableStateFlow(false)

    private val _timeout = MutableStateFlow(30.seconds)
    val timeout: StateFlow<Duration> = _timeout
*/

    private lateinit var configuration: AmountScreenConfiguration

    override fun handleEvent(event: PurchaseScreenUIEvent) {
        when (event) {
            is PurchaseScreenUIEvent.Init -> {
                configuration = event.configuration
                _timeout.value = configuration.returnToIdleTime.seconds

                idleTimeout(
                    timeout = timeout,
                    startArmed = true,
                    fireOnce = true,
                ).onEach {
                    setEffect {
                        PurchaseScreenUIEffect.NavigateBack
                    }
                }.launchIn(viewModelScope)
            }

            is PurchaseScreenUIEvent.SetUpUi -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                viewModelScope.launch {
                    val keypadMode =
                        if (configuration.calculatorEnabled) {
                            KeypadMode.Calculator
                        } else {
                            KeypadMode.PinPad
                        }

                    // Moto values, we can infer what we want to be auto selected first. (Default to mail order)
                    val motoState =
                            if (configuration.supportsMailOrder && configuration.supportsTelephoneOrder) {
                                MotoState.BothEnabled
                            } else if (configuration.supportsTelephoneOrder) {
                                MotoState.TelephoneEnabled
                            } else {
                                // Default to mail order, should never get here unless ui is configured incorrectly
                                MotoState.MailOrderEnabled
                            }


                    val isCalculatorEnabled =
                        when {
                            event.transactionFeature != AppFeaturesAndOptions.TransactionType.Purchase() -> false
                            else -> configuration.calculatorEnabled
                        }

                    val isCashoutSet =
                        if (!configuration.supportsPurchaseWithCashback) {
                            CashoutState.NotAllowed
                        } else {
                            state.isCashoutSet
                        }

                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    transactionFeature = event.transactionFeature,
                                    isCalculatorEnabled = isCalculatorEnabled,
                                    keypadMode = keypadMode,
                                    mailOrderSelected =
                                        motoState == MotoState.MailOrderEnabled || motoState == MotoState.BothEnabled,
                                    motoState = motoState,
                                    isCashoutSet = isCashoutSet,
                                ),
                        )
                    }
                }
            }

            is PurchaseScreenUIEvent.OnBackButtonClicked -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                // check to see if we are in the cashout screen and if ues go to previous screen
                if (state.isCashoutSet == CashoutState.Enabled) {
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    isCashoutSet = CashoutState.Requested,
                                    previousAmount = state.previousAmount,
                                    keypadMode = state.cashoutPreviousPadMode,
                                    isCalculatorEnabled = state.isCalculatorEnabled.not(),
                                    previousAmountDisplayExpression = state.previousAmount.toCurrencyFromCentsGrouped(),
                                    totalCalculatorAmount = state.previousAmount,
                                    entryCalculatorDisplayExpression =
                                        state.previousAmount.toCurrencyFromCentsGrouped(),
                                    pinPadDisplayExpression = state.previousAmount.toCurrencyFromCentsGrouped(),
                                ),
                        )
                    }
                } else {
                    setEffect {
                        PurchaseScreenUIEffect.NavigateBack
                    }
                }
            }

            is PurchaseScreenUIEvent.OnMailOrderToggled -> {
                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                mailOrderSelected = event.mailOrderSelected,
                            ),
                    )
                }
            }

            is PurchaseScreenUIEvent.OnCancelButtonClicked -> {
                setEffect {
                    PurchaseScreenUIEffect.NavigateBack
                }
            }

            is PurchaseScreenUIEvent.OnChargeButtonClicked -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                val isValidTransaction =
                    when (state.transactionFeature) {
                        is AppFeaturesAndOptions.TransactionType.CashOut -> {
                            state.cashoutAmount > BigDecimal.ZERO
                        }
                        else -> {
                            (state.totalCalculatorAmount > BigDecimal.ZERO || state.pinPadAmount > BigDecimal.ZERO)
                        }
                    }

                if (state.isCashoutSet == CashoutState.Requested) {
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    isCashoutSet = CashoutState.Enabled,
                                    cashoutPreviousPadMode = state.keypadMode,
                                    keypadMode = KeypadMode.PinPad,
                                    isCalculatorEnabled = false,
                                    previousAmount =
                                        if (state.keypadMode == KeypadMode.Calculator) {
                                            state.totalCalculatorAmount
                                        } else {
                                            state.pinPadAmount
                                        },
                                    previousAmountDisplayExpression =
                                        if (state.keypadMode == KeypadMode.Calculator) {
                                            state.totalCalculatorAmount.toCurrencyFromCentsGrouped()
                                        } else {
                                            state.pinPadAmount.toCurrencyFromCentsGrouped()
                                        },
                                    entryCalculatorRawExpression = "",
                                    entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                    pinPadDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                ),
                        )
                    }
                } else if (isValidTransaction) {
                    val transactionType =
                        AppFeaturesAndOptions.getTransactionTypeFromId(state.transactionFeature.id)
                            ?: AppFeaturesAndOptions.TransactionType.Purchase()

                    val amount =
                        when {
                            state.isCashoutSet == CashoutState.Enabled -> state.previousAmount
                            transactionType == AppFeaturesAndOptions.TransactionType.CashOut -> BigDecimal.ZERO
                            state.keypadMode == KeypadMode.Calculator -> state.totalCalculatorAmount
                            else -> state.pinPadAmount
                        }

                    val txnType =
                        if (state.isCashoutSet == CashoutState.Enabled && amount == BigDecimal.ZERO) {
                            AppFeaturesAndOptions.TransactionType.CashOut
                        } else {
                            transactionType
                        }

                    onUserActivity()

                    performTransaction(
                        amount = amount,
                        amountCashout = state.cashoutAmount,
                        transactionType = txnType,
                    )
                } else {
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    infoDialogPayload =
                                        InfoDialogPayload(
                                            title = "Entry Error",
                                            /*                                                resourceProvider.getString(
                                                                                                R.string.purchase_screen_format_error_title,
                                                                                            ),*/
                                            message = "Please enter a valid amount to proceed."
                                            /*                                                resourceProvider.getString(
                                                                                                R.string.purchase_screen_format_error_message,
                                                                                            ),*/
                                        ),
                                ),
                        )
                    }
                }
            }

            is PurchaseScreenUIEvent.OnAmountUpdated -> {
                onAmountKeyPressed(
                    key = event.keyPressed,
                    currentAmountOrEntry = event.amount,
                    keypadMode = (uiState.value as PurchaseScreenUIState.Ready).state.keypadMode,
                )
            }

            is PurchaseScreenUIEvent.OnCashOutToggled -> {
                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                isCashoutSet =
                                    if (event.toggleState) {
                                        CashoutState.Requested
                                    } else {
                                        CashoutState.NotSet
                                    },
                            ),
                    )
                }
            }

            is PurchaseScreenUIEvent.OnPinPadModeChanged -> {
                val currentState = (uiState.value as PurchaseScreenUIState.Ready).state

     /*           viewModelScope.launch {
                    setKeypadMode(event.pinMode)
                }*/

                if (event.pinMode == KeypadMode.Calculator) {
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    keypadMode = event.pinMode,
                                    entryCalculatorDisplayExpression =
                                        if (currentState.pinPadAmount !=
                                            BigDecimal.ZERO
                                        ) {
                                            event.displayExpression
                                        } else {
                                            BigDecimal.ZERO.toCurrencyFromCentsGrouped()
                                        },
                                    entryCalculatorRawExpression =
                                        if (currentState.pinPadAmount != BigDecimal.ZERO) {
                                            event.actualAmount.longValueExact().toString()
                                        } else {
                                            BigDecimal.ZERO.longValueExact().toString()
                                        },
                                    totalCalculatorAmount = BigDecimal.ZERO,
                                ),
                        )
                    }
                } else {
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    keypadMode = event.pinMode,
                                    pinPadDisplayExpression = event.displayExpression,
                                    pinPadAmount = event.actualAmount,
                                ),
                        )
                    }
                }
            }

            is PurchaseScreenUIEvent.ResetSate -> {
                val isCashoutSet =
                    if (!configuration.supportsPurchaseWithCashback) {
                        CashoutState.NotAllowed
                    } else {
                        CashoutState.NotSet
                    }
                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                pinPadDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                previousAmountDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                totalCalculatorAmount = BigDecimal.ZERO,
                                totalCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                previousAmount = BigDecimal.ZERO,
                                entryCalculatorRawExpression = "",
                                isCashoutSet = isCashoutSet,
                                cashoutAmount = BigDecimal.ZERO,
                                pinPadAmount = BigDecimal.ZERO,
                                pendingSign = PendingSign.PLUS,
                            ),
                    )
                }
            }

            is PurchaseScreenUIEvent.OnDismissInfoDialog -> {
                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                infoDialogPayload = null,
                            ),
                    )
                }
            }
        }
    }

    /**
     * Handles a keypad key press and updates the calculator amount expression accordingly.
     *
     * This function centralizes expression-building logic for all `PinPadKey` types.
     * It ensures that rules like decimal prevention, parentheses balancing, and
     * expression evaluation happen consistently in one place.
     *
     * @param key The keypad key that was pressed.
     * @param currentAmount The current expression or amount string before processing this key press.
     */

    private fun onAmountKeyPressed(
        key: PinPadKey,
        currentAmountOrEntry: String, // PinPad -> current formatted "$x.xx"; Calculator -> entryRaw
        keypadMode: KeypadMode = KeypadMode.PinPad,
    ) {
        when (keypadMode) {
            KeypadMode.PinPad -> handlePinPadKey(key, currentAmountOrEntry)
            KeypadMode.Calculator -> handleCalculatorKey(key, currentAmountOrEntry)
        }
    }

    private fun performTransaction(
        amount: BigDecimal,
        amountCashout: BigDecimal = BigDecimal.ZERO,
        transactionType: AppFeaturesAndOptions.TransactionType,
    ) {
        viewModelScope.launch {
            setEffect {
                PurchaseScreenUIEffect.PerformTransaction(
                    amount = amount.longValueExact(),
                    amountCashout = amountCashout.longValueExact(),
                    transactionType = transactionType
                )
            }
        }
    }


    // --- PinPad mode: classic cents keypad (keeps your existing UX) ---
    private fun handlePinPadKey(
        key: PinPadKey,
        currentFormatted: String,
    ) {
        when (key) {
            is PinPadKey.Digit -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                val inputLimit =
                    when (state.transactionFeature) {
                        AppFeaturesAndOptions.TransactionType.CashOut ->
                            configuration.maxCashoutAmount
                        AppFeaturesAndOptions.TransactionType.Refund ->
                            configuration.maxRefundAmount
                        else -> configuration.maxSaleAmount
                    }

                val updatedState =
                    if (state.isCashoutSet == CashoutState.Enabled ||
                        state.transactionFeature == AppFeaturesAndOptions.TransactionType.CashOut
                    ) {
                        val newCents =
                            state.cashoutAmount.multiply(BigDecimal(10)) +
                                BigDecimal(key.number)

                        if (newCents > BigDecimal(inputLimit)) {
                            val ready = (uiState.value as PurchaseScreenUIState.Ready).state
                            updateState {
                                PurchaseScreenUIState.Ready(
                                    state =
                                        ready.copy(
                                            infoDialogPayload =
                                                InfoDialogPayload(
                                                    title = "Limit reached",
                                                    message = "The amount exceeds the maximum amount of ${
                                                        BigDecimal(
                                                            inputLimit
                                                        ).toCurrencyFromCentsGrouped()
                                                    }",
                                                ),
                                        ),
                                )
                            }
                            return
                        }

                        val formatted = newCents.toCurrencyFromCentsGrouped()

                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    pinPadDisplayExpression = formatted,
                                    cashoutAmount = newCents,
                                ),
                        )
                    } else {
                        val newCents =
                            state.pinPadAmount.multiply(BigDecimal(10)) +
                                BigDecimal(key.number)

                        if (newCents > BigDecimal(inputLimit)) {
                            val ready = (uiState.value as PurchaseScreenUIState.Ready).state
                            updateState {
                                PurchaseScreenUIState.Ready(
                                    state =
                                        ready.copy(
                                            infoDialogPayload =
                                                InfoDialogPayload(
                                                    title = "Limit reached",
                                                    message = "The amount exceeds the maximum amount of ${
                                                        BigDecimal(
                                                            inputLimit
                                                        ).toCurrencyFromCentsGrouped()
                                                    }",
                                                ),
                                        ),
                                )
                            }
                            return
                        }

                        val formatted = newCents.toCurrencyFromCentsGrouped()

                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    pinPadDisplayExpression = formatted,
                                    pinPadAmount = newCents,
                                ),
                        )
                    }

                updateState { updatedState }
            }
            is PinPadKey.Delete -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                val updateState =
                    if (state.isCashoutSet == CashoutState.Enabled ||
                        state.transactionFeature == AppFeaturesAndOptions.TransactionType.CashOut
                    ) {
                        val centsStr = state.cashoutAmount.toString()

                        val dropped = centsStr.dropLast(n = 1)
                        val newCents = if (dropped.isEmpty()) BigDecimal.ZERO else dropped.toBigDecimal()
                        val formatted = newCents.toCurrencyFromCentsGrouped()

                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    pinPadDisplayExpression = formatted,
                                    cashoutAmount = newCents,
                                ),
                        )
                    } else {
                        val centsStr = state.pinPadAmount.toString()

                        val dropped = centsStr.dropLast(n = 1)
                        val newCents = if (dropped.isEmpty()) BigDecimal.ZERO else dropped.toBigDecimal()
                        val formatted = newCents.toCurrencyFromCentsGrouped()

                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    pinPadDisplayExpression = formatted,
                                    pinPadAmount = newCents,
                                ),
                        )
                    }
                updateState { updateState }
            }
            is PinPadKey.Clear -> {
                val state = (uiState.value as PurchaseScreenUIState.Ready).state

                val updatedState =
                    if (state.isCashoutSet == CashoutState.Enabled ||
                        state.transactionFeature == AppFeaturesAndOptions.TransactionType.CashOut
                    ) {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    totalCalculatorAmount = BigDecimal.ZERO,
                                    totalCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                    pinPadDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                    cashoutAmount = BigDecimal.ZERO,
                                    pendingSign = PendingSign.PLUS,
                                    entryCalculatorRawExpression = "",
                                    entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                ),
                        )
                    } else {
                        PurchaseScreenUIState.Ready(
                            state =
                                (uiState.value as PurchaseScreenUIState.Ready).state.copy(
                                    totalCalculatorAmount = BigDecimal.ZERO,
                                    totalCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                    pinPadDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                    pinPadAmount = BigDecimal.ZERO,
                                    pendingSign = PendingSign.PLUS,
                                    entryCalculatorRawExpression = "",
                                    entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                ),
                        )
                    }

                updateState { updatedState }
            }
            // ignore other keys in PinPad mode
            else -> Unit
        }
    }

    // --- Calculator mode: entry line + TOTAL tape calculator ---
    private fun handleCalculatorKey(
        key: PinPadKey,
        currentEntryRaw: String,
    ) {
        val ready = (uiState.value as PurchaseScreenUIState.Ready).state

        val saleLimit = configuration.maxSaleAmount

        /**
         * Attempts to commit the current entry (if any) into the running TOTAL.
         *
         * This is called when the user presses `=`, `+`, or `-`.
         *
         * - If [entryRaw] is blank, nothing is committed and the existing total is returned.
         * - Otherwise the raw string is normalized (e.g. "2500*" -> "2500*1") to make it parsable.
         * - The normalized string is parsed into a strict `Entry`.
         * - The entry is applied to the current [ready.totalCalculatorAmount] using the
         *   provided [signForCommit] (the operator in effect when committing).
         *
         * @param entryRaw the raw input string currently typed by the user.
         * @param signForCommit the sign (`PLUS` or `MINUS`) to use when applying this entry
         *                      to the total. Note this may override the `pendingSign`.
         * @return a [Pair]:
         *   - first: the new total after applying the entry
         *   - second: `true` if something was committed, `false` if input was blank
         *
         * @throws ParseException if the normalized string is still invalid and cannot be parsed.
         */

        fun commitIfAny(
            entryRaw: String,
            signForCommit: PendingSign,
        ): Pair<BigDecimal, Boolean> {
            if (entryRaw.isBlank()) return ready.totalCalculatorAmount to false
            val normalized = normalizeForCommit(entryRaw) // e.g., "2500*" -> "2500*1"
            val entry =
                EntryParser(lexEntry(normalized))
                    .parseEntry(
                        amountLimit = saleLimit,
                    )
            val newTotal = applyEntryToTotal(ready.totalCalculatorAmount, signForCommit, entry)
            return newTotal to true
        }

        /**
         * Updates the UI state with a new raw entry as the user types.
         *
         * This is called for every key press in Calculator mode.
         *
         * - The raw string is parsed into a tolerant [EntryDraft] so that incomplete
         *   inputs like "2500*", "%", or "10" are handled without errors.
         * - The draft is formatted with [formatEntryLiveDraft] to produce a user-friendly
         *   display string (no parentheses, no collapsing "*1").
         * - The state is updated with:
         *   - [entryCalculatorRawExpression] = the untouched raw input
         *   - [entryCalculatorDisplayExpression] = the formatted version for display
         *
         * @param raw the current raw string to set as the active entry.
         */

        fun setEntry(raw: String) {
            val draft = parseEntryDraft(raw) // tolerant parse for live UX
            val pretty = formatEntryLiveDraft(draft) // no parens, no *1 collapse
            updateState {
                PurchaseScreenUIState.Ready(
                    state =
                        ready.copy(
                            entryCalculatorRawExpression = raw,
                            entryCalculatorDisplayExpression = pretty, // your UI reads this for the entry line
                        ),
                )
            }
        }

        when (key) {
            is PinPadKey.Digit -> {
                val nextAmount = nextAmountCentsAfterDigit(currentEntryRaw, key.number) // left side only
                if (nextAmount != null && exceedsAmountLimit(nextAmount)) {
                    val ready = (uiState.value as PurchaseScreenUIState.Ready).state
                    updateState {
                        PurchaseScreenUIState.Ready(
                            state =
                                ready.copy(
                                    infoDialogPayload =
                                        InfoDialogPayload(
                                            title = "Limit reached",
                                            message = "The amount exceeds the maximum amount of ${
                                                BigDecimal(
                                                    saleLimit
                                                ).toCurrencyFromCentsGrouped()
                                            }",
                                        ),
                                ),
                        )
                    }
                    return
                }
                setEntry(currentEntryRaw + key.number)
            }
            is PinPadKey.Decimal -> setEntry("$currentEntryRaw.")
            is PinPadKey.Operator.Multiply -> setEntry("$currentEntryRaw*")
            is PinPadKey.Percent -> setEntry("$currentEntryRaw%")
            is PinPadKey.Delete -> {
                if (currentEntryRaw != "0") {
                    setEntry(currentEntryRaw.dropLast(1))
                }
            }

            is PinPadKey.Clear -> {
                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            ready.copy(
                                totalCalculatorAmount = BigDecimal.ZERO,
                                totalCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                pendingSign = PendingSign.PLUS,
                                entryCalculatorRawExpression = "",
                                pinPadDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                                entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                            ),
                    )
                }
            }

            // Commit entry and keep pendingSign unchanged
            is PinPadKey.Equals -> {
                val (newTotal, _) =
                    runCatching {
                        commitIfAny(currentEntryRaw, ready.pendingSign) // use current pending sign
                    }.getOrElse { ex ->
                        updateState {
                            PurchaseScreenUIState.Ready(
                                state =
                                    ready.copy(
                                        infoDialogPayload =
                                            InfoDialogPayload(
                                                title = "Input issue",
                                                message = ex.message ?: "Invalid entry",
                                            ),
                                    ),
                            )
                        }
                        return
                    }

                updateState {
                    PurchaseScreenUIState.Ready(
                        state =
                            ready.copy(
                                totalCalculatorAmount = newTotal,
                                totalCalculatorDisplayExpression = newTotal.toCurrencyFromCentsGrouped(),
                                entryCalculatorRawExpression = "",
                                entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                            ),
                    )
                }
            }

            // Commit and set next pending sign
            is PinPadKey.Operator.Add, is PinPadKey.Operator.Subtract -> {
                val (newTotal, committed) =
                    runCatching {
                        commitIfAny(
                            currentEntryRaw,
                            if (key is PinPadKey.Operator.Add) PendingSign.PLUS else PendingSign.MINUS,
                        )
                    }.getOrElse { ex ->
                        updateState {
                            PurchaseScreenUIState.Ready(
                                state =
                                    ready.copy(
                                        infoDialogPayload =
                                            InfoDialogPayload(
                                                title = "Input issue",
                                                message = ex.message ?: "Invalid entry",
                                            ),
                                    ),
                            )
                        }
                        return
                    }

                updateState {
                    newTotal.toPlainString()
                    PurchaseScreenUIState.Ready(
                        state =
                            ready.copy(
                                totalCalculatorAmount = newTotal,
                                totalCalculatorDisplayExpression = newTotal.toCurrencyFromCentsGrouped(),
                                pendingSign = PendingSign.PLUS, // <-- Plus should be the default sign.
                                entryCalculatorRawExpression = "",
                                entryCalculatorDisplayExpression = BigDecimal.ZERO.toCurrencyFromCentsGrouped(),
                            ),
                    )
                }
            }

            // Not used in this calculator
            is PinPadKey.Operator.Divide -> Unit

            else -> Unit
        }
    }
}
