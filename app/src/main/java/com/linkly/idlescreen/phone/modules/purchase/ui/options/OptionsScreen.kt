package com.linkly.idlescreen.phone.modules.purchase.ui.options

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.linkly.idlescreen.phone.modules.purchase.ui.title.StatusBarHeader
import com.linkly.idlescreen.phone.modules.purchase.ui.AppFeaturesAndOptions
import com.linkly.idlescreen.phone.modules.purchase.ui.purchase.components.utils.reportUserActivity
import kotlinx.coroutines.awaitCancellation

@Composable
fun OptionsScreen(
    viewModel: OptionsViewModel,
    onBackButtonClicked: () -> Unit,
    onNavigateToPurchaseFlow: (AppFeaturesAndOptions.TransactionType) -> Unit,
    performNonInputTransaction: (AppFeaturesAndOptions.TransactionType) -> Unit,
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

    // Collect UiEffects here
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is OptionsScreenUiEffect.NavigateBack -> {
                    onBackButtonClicked()
                }

                is OptionsScreenUiEffect.NavigateToPurchaseFlow -> {
                    onNavigateToPurchaseFlow(effect.destinationId)
                }

                is OptionsScreenUiEffect.PerformNonInputTransaction -> {
                    performNonInputTransaction(effect.operationId)
                }
            }
        }
    }

    val uiSate by viewModel.uiState.collectAsState()

    OptionsScreenContent(
        modifier = Modifier.reportUserActivity(viewModel::onUserActivity),
        uiState = uiSate as OptionScreenUiState.Ready,
        onItemClicked = {
            viewModel.setEvent(OptionsScreenUiEvent.OnItemClicked(itemId = it))
        },
        onBackButtonClicked = { viewModel.setEvent(OptionsScreenUiEvent.OnBackButtonClicked) },
    )
}

@Composable
fun OptionsScreenContent(
    modifier: Modifier = Modifier,
    uiState: OptionScreenUiState.Ready,
    onItemClicked: (AppFeaturesAndOptions.TransactionType) -> Unit,
    onBackButtonClicked: () -> Unit
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        StatusBarHeader(
            title = "Select Function Type",  //stringResource(id = R.string.options_screen_app_bar_header_text),
            onBackClick = { onBackButtonClicked() },
            rightIcon = { },
        )

        LazyColumn(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(uiState.sections) { section ->
                SectionWithGrid(
                    title = section.sectionTitle,
                    items = section.items,
                    onItemClicked = onItemClicked,
                )
            }
        }
    }
}

@Composable
fun SectionWithGrid(
    title: String,
    items: List<AppFeaturesAndOptions>,
    onItemClicked: (AppFeaturesAndOptions.TransactionType) -> Unit,
) {
    Column {
        Text(
            modifier = Modifier.padding(bottom = 8.dp),
            text = title,
            style =
                MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.primary,
                ),
        )

        val chunkedRows = items.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            chunkedRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowItems.forEach { item ->
                        GridTile(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            label = item.title, //stringResource(id = item.titleRes),
                            icon = item.icon,
                            onClick = { onItemClicked(item as AppFeaturesAndOptions.TransactionType) },
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                        )
                    }
                }
            }
        }
    }
}

// --- Helpers ---

@Composable
private fun GridTile(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
    ) {
        // No contentAlignment param here; we use an inner Box for centering
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(12.dp),
        ) {
            // ✅ Explicitly use the scope's constraints
            val w = this.maxWidth

            val iconSize =
                when {
                    w < 110.dp -> 30.dp
                    w < 150.dp -> 36.dp
                    else -> 28.dp
                }

            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(iconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    AdaptiveLabel(text = label, maxWidth = w) // pass the used scope value
                }
            }
        }
    }
}

@Composable
private fun AdaptiveLabel(
    text: String,
    maxWidth: Dp,
    maxLines: Int = 2,
) {
    // Use maxWidth from parent to adapt font size
    val fontSize =
        when {
            maxWidth < 110.dp -> 16.sp
            maxWidth < 150.dp -> 20.sp
            else -> 18.sp
        }
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        fontSize = fontSize,
        lineHeight = fontSize * 1.2f,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TransactionGridScreenPreview() {
    val sampleSections =
        listOf(
            GridSection(
                sectionTitle = "Standard Transactions", //stringResource(R.string.options_screen_transactions_section_title),
                items =
                    listOf(
                        AppFeaturesAndOptions.TransactionType.Purchase(),
                        AppFeaturesAndOptions.TransactionType.Refund,
                        AppFeaturesAndOptions.TransactionType.CashOut,
                    ),
            ),
            GridSection(
                sectionTitle = "MOTO Transactions",//stringResource(R.string.options_screen_moto_section_title),
                items =
                    listOf(
                        AppFeaturesAndOptions.TransactionType.MotoPurchase,
                        AppFeaturesAndOptions.TransactionType.MotoRefund,
                    ),
            ),
        )

    MaterialTheme {
        OptionsScreenContent(
            uiState = OptionScreenUiState.Ready(sections = sampleSections),
            onItemClicked = { },
            onBackButtonClicked = { },
        )
    }
}
