package com.linkly.idlescreen.phone.PayApp.screens

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.app.PayScreenBody
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.GetCardButton
import com.linkly.idlescreen.phone.plugin.PluginManager
import androidx.compose.foundation.shape.RoundedCornerShape
import com.linkly.idlescreen.phone.app.drawDefaultSalesBanner


@Composable
fun GetCardScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    extraButtons: List<GetCardButton> = emptyList(),
): Pair<NextStateResult?, PayState?> {
    val theme = PluginManager.getTheme()!!
    val leftPaneStyle = theme.style.payScreen?.leftPane
    val rightPaneStyle = theme.style.payScreen?.rightPane

    val fired = remember { mutableStateOf(false) }
    val cancelled = remember { mutableStateOf(false) }

    val cfg = LocalConfiguration.current
    val isActuallyLandscape = cfg.screenWidthDp > cfg.screenHeightDp

    val themeWantsSidePanes =
        ((leftPaneStyle?.widthDp ?: 0) > 0) || ((rightPaneStyle?.widthDp ?: 0) > 0) ||
            ((leftPaneStyle?.widthPercent ?: 0f) > 0f) || ((rightPaneStyle?.widthPercent ?: 0f) > 0f)

    val landscapeMode = isActuallyLandscape && themeWantsSidePanes


    //------- Define this screens sections that will get drawn somewhere.
    @Composable
    fun getCardBody(modifier1: Modifier) {
        Column(modifier = modifier1.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally ) {
            // Plugin-provided buttons shown above the prompt
            extraButtons.forEach { btn ->
                Button(onClick = {
                    transRec.cardType = btn.cardType
                    fired.value = true
                }) {
                    Text(btn.label)
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = "Please present or insert card.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Spacer(Modifier.height(16.dp))
            // Card-type shortcut buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    transRec.cardType = "VISA"
                    fired.value = true
                }) { Text("Visa Card") }

                Button(onClick = {
                    transRec.cardType = "AMEX"
                    fired.value = true
                }) { Text("Amex Card") }

                Button(onClick = {
                    transRec.cardType = "MASTERCARD"
                    fired.value = true
                }) { Text("Mastercard") }

                Button(onClick = {
                    transRec.cardType = "EFTPOS"
                    fired.value = true
                }) { Text("Eftpos") }
            }
        }
    }
    @Composable
    fun getCardButtons(modifier1: Modifier){
        Row(
            modifier = modifier1
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Footer",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Button(onClick = { fired.value = true }, modifier = Modifier.weight(1f)) {
                Text("OK")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { cancelled.value = true }, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
        }
    }

    @Composable
    fun DebugSection(
        name: String,
        modifier1: Modifier,
        color: Color,
        content: @Composable (Modifier) -> Unit
    ) {
        Box(
            modifier = modifier1
                .padding(4.dp)
                .border(2.dp, color, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Spacer(Modifier.height(6.dp))
                content(Modifier.fillMaxWidth())
            }
        }
    }

    //------ Provide helpers to draw the correct thing in each section according to the theme.
    @Composable
    fun drawBanner(modifier1: Modifier): Boolean {
        DebugSection(name = "BANNER", modifier1 = modifier1, color = Color(0xFF00E5FF)) { inner ->
            drawDefaultSalesBanner(theme, transRec, inner)
        }
        return true
    }

    @Composable
    fun drawHeader(modifier1: Modifier): Boolean {
        if (!landscapeMode) {
            DebugSection(name = "HEADER", modifier1 = modifier1, color = Color(0xFF76FF03)){}
            return true
        }
        return false
    }

    @Composable
    fun drawFooter(modifier1: Modifier): Boolean {
        if (!landscapeMode) {
            DebugSection(name = "FOOTER", modifier1 = modifier1, color = Color(0xFFFFD600)) { inner ->
                getCardButtons(inner)
            }
            return true
        }

        DebugSection(name = "FOOTER", modifier1 = modifier1, color = Color(0xFFFFD600)) { inner ->{}}

        return false
    }

    @Composable
    fun drawBody(modifier1: Modifier): Boolean {
        if (!landscapeMode) {
            DebugSection(name = "BODY", modifier1 = modifier1, color = Color(0xFFFF1744)) { inner ->
                getCardBody(inner)
            }
            return true
        }
        return false
    }

    @Composable
    fun drawLeftPanel(modifier1: Modifier): Boolean {
        DebugSection(name = "LEFT_PANE", modifier1 = modifier1, color = Color(0xFFB388FF)) {inner->
            getCardBody(inner)
        }
        return true
    }

    @Composable
    fun drawRightPanel(modifier1: Modifier): Boolean {
        DebugSection(name = "RIGHT_PANE", modifier1 = modifier1, color = Color(0xFFFF80AB)) { inner->
            getCardButtons(inner)
        }
        return true
    }

    PayScreenBody(
        theme = theme,
        leftPaneStyle = leftPaneStyle,
        rightPaneStyle = rightPaneStyle,
        modifier = modifier.fillMaxSize(),
        header = { drawHeader(it) },
        banner = { drawBanner(it) },
        body =   { drawBody(it)   },
        footer = { drawFooter(it) },
        leftPaneContent = { drawLeftPanel(it) },
        rightPaneContent = { drawRightPanel(it) },
    )

    return when {
        cancelled.value -> NextStateResult.STATE to PayState.CANCELLED
        fired.value -> NextStateResult.NEXT to null
        else -> null to null
    }
}
