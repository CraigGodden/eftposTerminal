package com.linkly.idlescreen.phone.PayApp.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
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
import com.linkly.idlescreen.phone.app.ScreenSection
import com.linkly.idlescreen.phone.app.SimpleIconOrEmoji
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
        showDefaultBanner = true,
        showCardLogoOnBanner = true,
        showCancelButton = true,
        actionText = "Present Card",
     //   actionTextLeftIcon = "icons/contactless-reverse.png",
        actionTextRightIcon = "icons/contactless-reverse.png",
    )
    val isActualLandscape = basePayScreen.isActualLandscape()
    //---- Draw differently if theme puts both sections on the Body
    val crs = theme.style.payScreen?.layout?.cardReadSection ?: "None"
    val crb = theme.style.payScreen?.layout?.cardButtonsSection ?: "None"
    val bothComposablesOnBody = (crs == "BODY" && crb == "BODY") && isActualLandscape

    val fired = remember { mutableStateOf(false) }
    val cancelled = remember { mutableStateOf(false) }

    @Composable
    fun drawTinyCardBody(section: ScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null ) {
    }
    fun drawLandscapeCardBody(section: ScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null ) {
    }
    fun drawPortraitCardBody(section: ScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null ) {
    }

    @Composable
    fun getCardSelection(section: ScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null ) {
        Log.d("GetCardScreen", "getCardSelection width: $w, height: $h")
        Column(
            // Important: don't fill the whole parent height, otherwise it will overlap with buttons
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("W: $w, H: $h", color = Color.White)
            Box(
                modifier = Modifier.clickable {
                    transRec.cardType = "Visa"
                    fired.value = true },
            ) {
                SimpleIconOrEmoji(
                    iconValue = "icons/contactless-reverse.png",
                    size = 128.dp,
                )
            }

        }
    }
    @Composable
    fun getCardButtons(section: ScreenSection, modifier: Modifier, w: Dp? = null, h: Dp? = null ) {

        data class CardBtn(val label: String, val cardType: String)

        Log.d("GetCardScreen", "getCardButtons width: $w, height: $h")
        val buttons = buildList {
            extraButtons.forEach { add(CardBtn(it.label, it.cardType)) }
            add(CardBtn("Alp Pay", "AliPay"))
        }

        // Heuristic sizing: estimate if we can fit a vertical stack.
        // (Compose doesn't give us measured child heights here; we rely on theme-style-ish defaults.)
        val buttonHeightEstimate = 48.dp
        val gapEstimate = 8.dp
        val headerEstimate = 24.dp

        val requiredVertical = (headerEstimate.value +
            (buttons.size * buttonHeightEstimate.value) +
            ((buttons.size - 1).coerceAtLeast(0) * gapEstimate.value)
        ).dp

        val canFitVertically = h != null && requiredVertical <= h

        Column(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("W: $w, H: $h", color = Color.White)

            Spacer(Modifier.height(8.dp))

            if (canFitVertically) {
                // Draw buttons down the screen.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(gapEstimate)
                ) {
                    buttons.forEach { b ->
                        Button(
                            onClick = {
                                transRec.cardType = b.cardType
                                fired.value = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(b.label)
                        }
                    }
                }
            } else {
                // Fall back to wrapping buttons.
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buttons.forEach { b ->
                        Button(
                            onClick = {
                                transRec.cardType = b.cardType
                                fired.value = true
                            },
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .widthIn(min = 120.dp)
                        ) {
                            Text(b.label)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun DrawCardSelectionAndButtonsSideBySide(
        section: ScreenSection,
        modifier: Modifier,
        w: Dp? = null,
        h: Dp? = null,
    ) {
        // Invisible container that splits the whole available area in half.
        Row(modifier = modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(end = 8.dp),
            ) {
                // Each half gets its own width; pass that down as w for more accurate child sizing.
                val halfW = w?.let { it / 2 }
                getCardSelection(section, Modifier.fillMaxWidth(), halfW, h)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 8.dp),
            ) {
                val halfW = w?.let { it / 2 }
                getCardButtons(section, Modifier.fillMaxWidth(), halfW, h)
            }
        }
    }
    //-------- Theme Defined Sections
    // Render selection and buttons via separate sections (as before).
    // Ensure they don't overlap by having each renderer wrap to content height.
    basePayScreen.addSection(
         sectionName = basePayScreen.parseToSection(payScreenLayout?.cardReadSection),
         renderer = { section, m, w, h ->


            // Ideas for this?????
            if (h!! < 160.dp) {
                drawTinyCardBody(section, m, w, h)
            }
            else if (isActualLandscape) {
                drawLandscapeCardBody(section, m, w, h)
            }
            else {
                drawPortraitCardBody(section, m, w, h)
            }



                   if (bothComposablesOnBody) {
                Column(modifier = m.fillMaxWidth()) {

                    DrawCardSelectionAndButtonsSideBySide(section, Modifier.fillMaxWidth(), w, h)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Card selection and buttons side-by-side and ..............................",
                        color = Color.White
                    )
                }
            } else {
                getCardSelection(section, m.fillMaxWidth().wrapContentHeight(), w, h)
            }
        }
    )

    basePayScreen.addSection(
        sectionName = basePayScreen.parseToSection(payScreenLayout?.cardButtonsSection),
        renderer = { section, m, w, h ->
            if (!bothComposablesOnBody) {
                getCardButtons(section, m.fillMaxWidth().wrapContentHeight(), w, h)
            }
        }
    )

    basePayScreen.RenderBody (modifier, onCancel = { cancelled.value = true })

    return when {
        cancelled.value -> NextStateResult.STATE to PayState.CANCELLED
        fired.value -> NextStateResult.NEXT to null
        else -> null to null
    }
}
