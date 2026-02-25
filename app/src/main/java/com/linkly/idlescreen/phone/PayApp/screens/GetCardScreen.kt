package com.linkly.idlescreen.phone.PayApp.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.NextStateResult
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.plugin.GetCardButton
import androidx.compose.ui.unit.Dp
import com.linkly.idlescreen.phone.app.PayScreenBase
import com.linkly.idlescreen.phone.app.PayScreenSection
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme


@Composable
fun getCardScreen(
    transRec: TransRec,
    modifier: Modifier = Modifier,
    extraButtons: List<GetCardButton> = emptyList(),
): Pair<NextStateResult?, PayState?> {

    val theme = LocalTheme.current
    val payScreenLayout = theme.style.payScreen?.layout
    val basePayScreen = PayScreenBase(
        theme = theme,
        transRec = transRec,
        useDefaultBanner = true,
        showCardLogoOnBanner = true,
        showCancelButton = true
    )
    val isLandscape = basePayScreen.isLandScapeFromTheme()

    val fired = remember { mutableStateOf(false) }
    val cancelled = remember { mutableStateOf(false) }


    //------- Define these screens sections that will get drawn somewhere.
    @Composable
    fun getCardSelection(section: PayScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null) {

        // If we have limited depth, draw a grid of buttons ( landscape)
        // else draw a list of buttons down the screen.


        Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally ) {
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
    fun getCardButtons(section: PayScreenSection,modifier: Modifier, w: Dp? = null, h: Dp? = null){
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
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

    //-------- Theme Defined Sections
    basePayScreen.addSection(
        themeKey = payScreenLayout?.cardReadSection ?: PayScreenSection.BODY.name,
        renderer = { section, m, w, h -> getCardSelection(section, m, w, h) }
    )
    basePayScreen.addSection(
        themeKey = payScreenLayout?.cardButtonsSection ?: PayScreenSection.BODY.name,
        renderer = { section, m, w, h -> getCardButtons(section, m, w, h) }
    )

    basePayScreen.RenderPayScreenBody(modifier, onCancel = { cancelled.value = true })

    return when {
        cancelled.value -> NextStateResult.STATE to PayState.CANCELLED
        fired.value -> NextStateResult.NEXT to null
        else -> null to null
    }
}
