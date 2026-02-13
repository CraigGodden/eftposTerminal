package com.linkly.idlescreen.phone.modules.purchase.ui.purchase

import android.annotation.SuppressLint
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.repeatOnLifecycle
import com.linkly.idlescreen.phone.modules.purchase.ui.title.StatusBarHeader
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.AmountPanelDualAmounts
import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.IconOnSurface
import com.linkly.idlescreen.phone.modules.purchase.ui.icons.PurchaseIcons
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.AmountPanel
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.LinklyPrimaryActionButton
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.LinklySecondaryActionButton
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.ScaledIcon
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.SimpleAlertDialog
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.chip.ChipToggle
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.utils.reportUserActivity
import java.math.BigDecimal
import kotlin.math.ceil
import kotlinx.coroutines.awaitCancellation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close



// Size spacing values
data object Size {
    val xSmall: Dp = 4.dp // Very tight spacing
    val small: Dp = 8.dp // Small padding or gap
    val normal: Dp = 16.dp // Default padding for most components
    val large: Dp = 24.dp // Larger spacing for section separation
    val xLarge: Dp = 36.dp // Big padding for major layouts
    val xxLarge: Dp = 48.dp // Extra large padding for hero sections/banners
}

// -- Mode Enum --
enum class KeypadMode(
    val id: Int,
) {
    PinPad(0),
    Calculator(1),
    ;

    fun columns(): Int = if (this == Calculator) 4 else 3

    companion object {
        fun fromId(id: Int): KeypadMode = values().find { it.id == id } ?: PinPad // default fallback
    }
}

// -- Cashout State Enum --
enum class CashoutState {
    NotSet,
    Requested,
    Enabled,
    NotAllowed,
}

// -- Sealed Key Model --
sealed class PinPadKey {
    data class Digit(
        val number: Int,
    ) : PinPadKey()

    object Decimal : PinPadKey()

    sealed class Operator(
        val iconVector: ImageVector? = null,
        val contentDescription: String? = null,
    ) : PinPadKey() {
        object Add : Operator(Icons.Default.Add, contentDescription = "Add")

        object Subtract : Operator(iconVector = PurchaseIcons.Remove, contentDescription = "Subtract")

        object Multiply : Operator(Icons.Default.Close, contentDescription = "Multiply")

        // Use drawable resource for divide
        object Divide : Operator(contentDescription = "Divide")
    }

    object Equals : PinPadKey()

    object Clear : PinPadKey()

    object Delete : PinPadKey()

    object Calculator : PinPadKey()

    object Parentheses : PinPadKey()

    object Percent : PinPadKey()
}

@Composable
fun PinPadKey.iconPainter(): Painter? =
    when (this) {
        is PinPadKey.Operator ->
            when {
                iconVector != null -> rememberVectorPainter(iconVector)
                else -> null
            }

        PinPadKey.Delete -> rememberVectorPainter(PurchaseIcons.Backspace)
        PinPadKey.Calculator -> rememberVectorPainter(PurchaseIcons.Calculator)
        PinPadKey.Equals -> rememberVectorPainter(PurchaseIcons.Equals)
        PinPadKey.Clear -> null
        else -> null
    }

@Composable
fun PinPadKey.label(): String =
    when (this) {
        is PinPadKey.Digit -> number.toString()
        PinPadKey.Decimal -> "."
        PinPadKey.Equals -> "="
        PinPadKey.Clear -> "C"
        PinPadKey.Delete, PinPadKey.Calculator -> ""
        PinPadKey.Parentheses -> "()"
        PinPadKey.Percent -> "%"
        PinPadKey.Operator.Divide -> "/"
        else -> ""
    }

// -- Composables --

@Composable
fun CalculatorToggleButton(
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface
    val fg = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface

    IconOnSurface(
        iconImage = PurchaseIcons.Calculator,
        contentDescription = "Calculator",
        surfaceColor = bg,
        iconColor = fg,
        onClick = onClick,
    )
}

@Composable
fun KeypadButton(
    modifier: Modifier = Modifier,
    key: PinPadKey,
    onClick: () -> Unit,
    iconScale: Float = 0.4f, // expose a knob to tune per layout
    minIconDp: Dp = 18.dp,
    maxIconDp: Dp = 56.dp,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    ) {
        val painter = key.iconPainter()
        if (painter != null) {
            ScaledIcon(
                painter = painter,
                contentDescription = key.label(),
                tint = MaterialTheme.colorScheme.onSurface,
                iconScale = iconScale,
                minIconDp = minIconDp,
                maxIconDp = maxIconDp,
            )
        } else {
            Text(
                key.label(),
                // keep text readable on small buttons
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun PurchaseScreen(
    transactionFeature: AppFeaturesAndOptions,
    viewModel: PurchaseViewModel,
    onPerformTransaction: (amount: Long, amountCashout: Long, transactionType: AppFeaturesAndOptions.TransactionType) -> Unit,
    onBackButtonClicked: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Gate timer by visibility (RESUMED ~ visible/interactive)
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.setTimerEnabled(true)
            try {
                awaitCancellation()
            } finally {
                viewModel.setTimerEnabled(false)
            }
        }
    }

    // Init the viewmodel and state
    LaunchedEffect(transactionFeature) {
        viewModel.setEvent(
            PurchaseScreenUIEvent.SetUpUi(
                transactionFeature = transactionFeature,
            ),
        )
    }

    // Collect UiEffects here
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {

                is PurchaseScreenUIEffect.NavigateBack -> {
                    onBackButtonClicked()
                }

                is PurchaseScreenUIEffect.PerformTransaction -> {
                    onPerformTransaction(
                        effect.amount,
                        effect.amountCashout ?: 0L,
                        effect.transactionType,
                    )
                }
            }
        }
    }

    val uiSate by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.setEvent(
            PurchaseScreenUIEvent
                .ResetSate,
        )
    }

    PurchaseScreenContent(
        modifier = Modifier.reportUserActivity(viewModel::onUserActivity),
        uiState = uiSate as PurchaseScreenUIState.Ready,
        onToggleMode = { keypadMode, displayExpression, actualAmount ->
            viewModel.setEvent(
                PurchaseScreenUIEvent.OnPinPadModeChanged(
                    pinMode = keypadMode,
                    displayExpression = displayExpression,
                    actualAmount = actualAmount,
                ),
            )
        },
        onAmountChange = { amount, keyPressed ->
            viewModel.setEvent(PurchaseScreenUIEvent.OnAmountUpdated(amount = amount, keyPressed = keyPressed))
        },
        onCancelButtonClicked = { viewModel.setEvent(PurchaseScreenUIEvent.OnCancelButtonClicked) },
        onChargeButtonClicked = { viewModel.setEvent(PurchaseScreenUIEvent.OnChargeButtonClicked) },
        onBackButtonClicked = { viewModel.setEvent(PurchaseScreenUIEvent.OnBackButtonClicked) },
        onCashOutChipToggled = { viewModel.setEvent(PurchaseScreenUIEvent.OnCashOutToggled(toggleState = it)) },
        onMotoToggle = { viewModel.setEvent(PurchaseScreenUIEvent.OnMailOrderToggled(mailOrderSelected = it)) },
        onInfoDialogConfirmClicked = { viewModel.setEvent(PurchaseScreenUIEvent.OnDismissInfoDialog) },
        calculatorEnabled = (uiSate as PurchaseScreenUIState.Ready).state.isCalculatorEnabled,
    )
}

/**
 * Dual-mode screen that presents either a PIN pad or a calculator-style keypad
 * depending on [keypadMode]. The layout ensures that all static content (header,
 * amount display, buttons, etc.) maintains fixed sizing, while the keypad grid
 * adapts to occupy the remaining vertical space.
 *
 * The keys in the grid are automatically resized by calculating their height
 * based on the number of rows and the available height using [BoxWithConstraints].
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun PurchaseScreenContent(
    modifier: Modifier = Modifier,
    uiState: PurchaseScreenUIState.Ready,
    onToggleMode: (keypadMode: KeypadMode, displayExpression: String, actualAmount: BigDecimal) -> Unit,
    onMotoToggle: (isMail: Boolean) -> Unit,
    onAmountChange: (amount: String, keyPressed: PinPadKey) -> Unit,
    onChargeButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit,
    onBackButtonClicked: () -> Unit,
    onCashOutChipToggled: (Boolean) -> Unit,
    onInfoDialogConfirmClicked: () -> Unit,
    calculatorEnabled: Boolean,
) {
    // Key definitions depending on mode
    val keys =
        when (uiState.state.keypadMode) {
            KeypadMode.PinPad ->
                listOf(
                    PinPadKey.Digit(1),
                    PinPadKey.Digit(2),
                    PinPadKey.Digit(3),
                    PinPadKey.Digit(4),
                    PinPadKey.Digit(5),
                    PinPadKey.Digit(6),
                    PinPadKey.Digit(7),
                    PinPadKey.Digit(8),
                    PinPadKey.Digit(9),
                    PinPadKey.Clear,
                    PinPadKey.Digit(0),
                    PinPadKey.Delete,
                )

            KeypadMode.Calculator ->
                listOf(
                    PinPadKey.Digit(1),
                    PinPadKey.Digit(2),
                    PinPadKey.Digit(3),
                    PinPadKey.Operator.Multiply,
                    PinPadKey.Digit(4),
                    PinPadKey.Digit(5),
                    PinPadKey.Digit(6),
                    PinPadKey.Operator.Subtract,
                    PinPadKey.Digit(7),
                    PinPadKey.Digit(8),
                    PinPadKey.Digit(9),
                    PinPadKey.Operator.Add,
                    PinPadKey.Delete,
                    PinPadKey.Digit(0),
                    PinPadKey.Percent,
                    PinPadKey.Equals,
                )
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
    ) {
        StatusBarHeader(
            title =
                    if (uiState.state.isCashoutSet == CashoutState.Enabled) {
                        "Cash Out"
                    } else {
                        uiState.state.transactionFeature.title
                    },

            onBackClick = { onBackButtonClicked() },
            rightIcon =
                if (calculatorEnabled) {
                    {
                        CalculatorToggleButton(
                            isSelected = uiState.state.keypadMode == KeypadMode.Calculator,
                            onClick = {
                                onToggleMode(
                                    if (uiState.state.keypadMode == KeypadMode.PinPad) {
                                        KeypadMode.Calculator
                                    } else {
                                        KeypadMode.PinPad
                                    },
                                    if (uiState.state.keypadMode == KeypadMode.PinPad) {
                                        uiState.state.pinPadDisplayExpression
                                    } else {
                                        uiState.state.totalCalculatorDisplayExpression
                                    },
                                    if (uiState.state.keypadMode == KeypadMode.PinPad) {
                                        uiState.state.pinPadAmount
                                    } else {
                                        uiState.state.totalCalculatorAmount
                                    },
                                )
                            },
                        )
                    }
                } else {
                    { }
                },
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(Size.small),
        ) {
            Spacer(modifier = Modifier.height(Size.small))

            if (uiState.state.isCashoutSet == CashoutState.Enabled) {
                AmountPanelDualAmounts(
                    amountPrevious = uiState.state.previousAmountDisplayExpression,
                    amount =
                        if (uiState.state.keypadMode == KeypadMode.PinPad) {
                            uiState.state.pinPadDisplayExpression
                        } else {
                            uiState.state.entryCalculatorDisplayExpression
                        },
                    amountPreviousLabel = "Purchase",//stringResource(R.string.mpos_user_action_purchase),
                    amountLabel = "Cash Out"//stringResource(R.string.mpos_user_action_cashout),
                )

                Spacer(modifier = Modifier.height(Size.small))
            } else {
                if (uiState.state.keypadMode == KeypadMode.Calculator) {
                    AmountPanelDualAmounts(
                        amountPrevious = "Total:${uiState.state.totalCalculatorDisplayExpression}",
                        amount =
                            if (uiState.state.keypadMode == KeypadMode.PinPad) {
                                uiState.state.pinPadDisplayExpression
                            } else {
                                uiState.state.entryCalculatorDisplayExpression
                            },
                        amountPreviousLabel = "AC",// stringResource(R.string.purchase_screen_calculator_clear_button_text),
                        labelPreviousStyle =
                            MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        onPreviousLineDescriptionClicked = {
                            onAmountChange(
                                uiState.state.entryCalculatorRawExpression,
                                PinPadKey.Clear,
                            )
                        },
                    )
                } else {
                    AmountPanel(
                        amount =
                            if (uiState.state.keypadMode == KeypadMode.PinPad) {
                                uiState.state.pinPadDisplayExpression
                            } else {
                                uiState.state.entryCalculatorDisplayExpression
                            },
                        label = uiState.state.transactionFeature.title,
                    )
                }

                Spacer(modifier = Modifier.height(Size.normal))

                if (uiState.state.transactionFeature is AppFeaturesAndOptions.TransactionType.Purchase) {
                    KeypadHeaderRow(
                        isCashoutSet = uiState.state.isCashoutSet,
                        onCashOutChipToggled = onCashOutChipToggled,
                    )

                    Spacer(modifier = Modifier.height(Size.small))
                } else if (uiState.state.transactionFeature is AppFeaturesAndOptions.TransactionType.MotoPurchase ||
                    uiState.state.transactionFeature is AppFeaturesAndOptions.TransactionType.MotoRefund
                ) {
                    KeypadHeaderRowMoto(
                        mailOrderSelected = uiState.state.mailOrderSelected,
                        telephoneOrderSelected = !uiState.state.mailOrderSelected,
                        motoState = uiState.state.motoState,
                        onSelection = onMotoToggle,
                    )

                    Spacer(modifier = Modifier.height(Size.small))
                }
            }

            /**
             * Dynamic keypad area.
             * We use [BoxWithConstraints] to determine how much vertical space is left for the keypad.
             * Based on the number of rows (determined by number of keys and columns), we divide the
             * available height and assign each key a calculated height.
             */
            //@SuppressLint("UnusedBoxWithConstraintsScope")
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f), // occupies all remaining space between header and bottom buttons
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(), // ❗ no weight() here
                ) {
                    val columns = uiState.state.keypadMode.columns()
                    val rows = ceil(keys.size / columns.toFloat()).toInt()

                    // Minimum gaps you want to GUARANTEE
                    val hGap = Size.small // horizontal gap between columns
                    val vGapMin = Size.small // minimum vertical gap between rows

                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    // Calculate cell dimensions with smooth transitions
                    val targetCellWidth = (availableWidth - (columns - 1) * hGap) / columns
                    val targetCellHeight = (availableHeight - (rows - 1) * vGapMin) / rows

                    // Animate the cell dimensions for smooth transitions
                    val animatedCellWidth by animateDpAsState(
                        targetValue = targetCellWidth,
                        animationSpec = tween(durationMillis = 50, easing = EaseOutQuart),
                        label = "cellWidth",
                    )

                    val animatedCellHeight by animateDpAsState(
                        targetValue = targetCellHeight,
                        animationSpec = tween(durationMillis = 50, easing = EaseOutQuart),
                        label = "cellHeight",
                    )

                    // Calculate actual vertical gap based on the cell height
                    val totalCellHeight = rows * targetCellHeight
                    val remainingHeight = availableHeight - totalCellHeight
                    val actualRowGap =
                        if (rows > 1) {
                            (remainingHeight / (rows - 1)).coerceAtLeast(vGapMin)
                        } else {
                            0.dp
                        }

                    // Calculate edge padding for vertical centering
                    val usedHeight = totalCellHeight + (rows - 1) * actualRowGap
                    val edgePad = ((availableHeight - usedHeight) / 2).coerceAtLeast(0.dp)

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        userScrollEnabled = false,
                        verticalArrangement = Arrangement.spacedBy(actualRowGap),
                        horizontalArrangement = Arrangement.spacedBy(hGap),
                        // No horizontal padding to avoid extra inset; vertical only for centering
                        contentPadding = PaddingValues(top = edgePad, bottom = edgePad),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(keys) { key ->
                            KeypadButton(
                                key = key,
                                modifier = Modifier.size(animatedCellWidth, animatedCellHeight),
                                onClick = {
                                    if (uiState.state.keypadMode == KeypadMode.Calculator) {
                                        onAmountChange(
                                            uiState.state.entryCalculatorRawExpression,
                                            key,
                                        )
                                    } else {
                                        onAmountChange(uiState.state.pinPadDisplayExpression, key)
                                    }
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Size.normal))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Size.normal),
            ) {
                LinklySecondaryActionButton(
                    modifier = Modifier.weight(1f),
                    buttonLabel = "Cancel", // stringResource(id = R.string.purchase_screen_cancel_button_text),
                    onClick = onCancelButtonClicked,
                )

                LinklyPrimaryActionButton(
                    modifier = Modifier.weight(1f),
                    buttonLabel =
                        //stringResource(
                            //id =
                                if (uiState.state.isCashoutSet == CashoutState.Requested) {
                                    "Continue" //R.string.purchase_screen_continue_button_text "Continue"
                                } else {
                                    "Pay" //R.string.purchase_screen_pay_button_text
                                },
                        //),
                    onClick = onChargeButtonClicked,
                )
            }
        }
    }

    SimpleAlertDialog(
        showDialog = uiState.state.infoDialogPayload != null,
        onConfirm = onInfoDialogConfirmClicked,
        title = uiState.state.infoDialogPayload?.title ?: "",
        message = uiState.state.infoDialogPayload?.message ?: "",
    )
}

@Composable
fun KeypadHeaderRowMoto(
    mailOrderSelected: Boolean,
    telephoneOrderSelected: Boolean,
    motoState: MotoState,
    onSelection: (isMail: Boolean) -> Unit,
) {
    var chipHeightDp by remember { mutableStateOf<Dp?>(null) }
    val context = LocalDensity.current

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = Size.small),
        horizontalArrangement = Arrangement.spacedBy(Size.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (motoState == MotoState.MailOrderEnabled || motoState == MotoState.BothEnabled) {
            ChipToggle(
                label = "Mail Order",
                isChecked = mailOrderSelected,
                onCheckedChange = {
                    if (!mailOrderSelected) {
                        onSelection(true)
                    }
                },
                modifier =
                    Modifier
                        .weight(1f)
                        .onGloballyPositioned { coordinates ->
                            chipHeightDp = with(context) { coordinates.size.height.toDp() }
                        },
            )
        }

        if (motoState == MotoState.TelephoneEnabled || motoState == MotoState.BothEnabled) {
            ChipToggle(
                label = "Tele Order",
                isChecked = telephoneOrderSelected,
                onCheckedChange = {
                    if (!telephoneOrderSelected) {
                        onSelection(false)
                    }
                },
                modifier =
                    Modifier
                        .weight(1f)
                        .onGloballyPositioned { coordinates ->
                            chipHeightDp = with(context) { coordinates.size.height.toDp() }
                        },
            )
        }

        if (motoState != MotoState.BothEnabled) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun KeypadHeaderRow(
    isCashoutSet: CashoutState,
    onCashOutChipToggled: (Boolean) -> Unit,
) {
    // Holds the measured height of the chip
    var chipHeightDp by remember { mutableStateOf<Dp?>(null) }
    val context = LocalDensity.current

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = Size.small),
        horizontalArrangement = Arrangement.spacedBy(Size.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isCashoutSet != CashoutState.NotAllowed) {
            ChipToggle(
                label = "Cash Out", //stringResource(id = R.string.purchase_screen_cash_out_button_text),
                isChecked = isCashoutSet == CashoutState.Requested,
                onCheckedChange = onCashOutChipToggled,
                modifier =
                    Modifier
                        .weight(1f)
                        .onGloballyPositioned { coordinates ->
                            chipHeightDp = with(context) { coordinates.size.height.toDp() }
                        },
            )
        }
        // Enforces button only takes up "half" the space until the products button is added back
        Spacer(modifier = Modifier.weight(1f))
    }
}

// -- Previews --
@Preview(showBackground = true, showSystemUi = true, name = "PIN Pad Mode")
@Composable
fun PreviewPinPadMode() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.Purchase(),
                            keypadMode = KeypadMode.PinPad,
                            isCashoutSet = CashoutState.NotSet,
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}

// -- Previews --
@Preview(showBackground = true, showSystemUi = true, name = "PIN Pad Mode no cash")
@Composable
fun PreviewPinPadModeNoCash() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.Purchase(),
                            keypadMode = KeypadMode.PinPad,
                            isCashoutSet = CashoutState.NotAllowed,
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "PIN Pad Mode")
@Composable
fun PreviewCalculatorMode() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.Purchase(),
                            keypadMode = KeypadMode.Calculator,
                            isCashoutSet = CashoutState.NotSet,
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Cashout Toggled Mode")
@Composable
fun PreviewCashoutToggled() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.Purchase(),
                            keypadMode = KeypadMode.PinPad,
                            isCashoutSet = CashoutState.Enabled,
                            totalCalculatorAmount = BigDecimal(1000L),
                            previousAmount = BigDecimal(500L),
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Cashout Entry Mode")
@Composable
fun PreviewEntryDualAmounts() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.Purchase(),
                            keypadMode = KeypadMode.PinPad,
                            isCashoutSet = CashoutState.Enabled,
                            totalCalculatorAmount = BigDecimal(1000L),
                            previousAmount = BigDecimal(500L),
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Moto Mode")
@Composable
fun PreviewEntryMoto() {
    MaterialTheme {
        PurchaseScreenContent(
            uiState =
                PurchaseScreenUIState.Ready(
                    state =
                        PurchaseScreenState(
                            transactionFeature = AppFeaturesAndOptions.TransactionType.MotoPurchase,
                            keypadMode = KeypadMode.PinPad,
                            isCashoutSet = CashoutState.Enabled,
                            totalCalculatorAmount = BigDecimal(1000L),
                            previousAmount = BigDecimal(500L),
                            motoState = MotoState.BothEnabled,
                            mailOrderSelected = true,
                        ),
                ),
            onToggleMode = { _, _, _ -> },
            onAmountChange = { _, _ -> },
            onChargeButtonClicked = { },
            onCancelButtonClicked = { },
            onBackButtonClicked = { },
            onCashOutChipToggled = { },
            onMotoToggle = {},
            onInfoDialogConfirmClicked = { },
            calculatorEnabled = true,
        )
    }
}
