package com.linkly.idlescreen.phone.modules.testmodule.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.asComposeTextStyle
import com.linkly.idlescreen.phone.app.toComposeTextStyle
import com.linkly.idlescreen.phone.plugin.ModuleResult
import com.linkly.idlescreen.phone.plugin.PluginManager
import kotlinx.coroutines.delay

@Composable
fun TestModuleFullScreen(
    transRec: TransRec,
    modifier: Modifier,
    internationalCardReadCount: Int,
    wechat: Boolean,
    onFinished: (ModuleResult) -> Unit
) {
    val (title, body) = when (transRec.currentState) {
        PayState.START ->
            "TestModule - Txn Start" to "Transaction is starting from TestModule."
        PayState.GET_CARD ->
            "TestModule - GET CARD" to "from TestModule."
        PayState.GET_PIN ->
            "TestModule - PIN Entry" to "Custom PIN entry UI from TestModule."
        PayState.PROCESSING ->
            "TestModule - Processing" to "Processing transaction in TestModule."
        PayState.CANCELLED,
        PayState.END ->
            "TestModule - Txn Complete" to "Custom completion UI from TestModule."
        PayState.AFTER_CARD_READ -> {
            if (wechat) "TestModule - WeChat Card" to "WeChat card event (TestModule)"
            else        "TestModuleImpl" to "International card full-screen UI"
        }
        PayState.PRINTING ->
            "TestModule - Printing" to "Printing receipts in TestModule."
        PayState.POWER_UP ->
            "TestModule - Power Up " to "Power Up in TestModule."
        else ->
            "TestModule - State" to "PayState is ${transRec.currentState}"
    }

    val show_cancel = transRec.currentState != PayState.POWER_UP

    Box(
        modifier = modifier.fillMaxSize().background(Color(0xFF004D40)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text(
                text = "Amount: $" + "%.2f".format(transRec.tamounts.amount / 100.0),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Text(
                text = "International cards seen: $internationalCardReadCount",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { onFinished(ModuleResult.Continue) }) {
                    Text("OK")
                }
                if (show_cancel) {
                    Button(onClick = { onFinished(ModuleResult.EndCancel) }) {
                        Text("Cancel sale")
                    }
                }
            }
        }
    }
}

@Composable
fun TestModulePowerUpScreen(
    transRec: TransRec,
    modifier: Modifier,
    onFinished: (ModuleResult) -> Unit
) {
    val title = "Test Module Power-up Screen."
    val body = "..."

    LaunchedEffect(Unit)
    {
        delay(1000L)
        onFinished(ModuleResult.Continue)
    }
    Box(
        modifier = modifier.fillMaxSize().background(Color(0xFF004D40)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Style test",
                style = "launchBarTextStyle".asComposeTextStyle()
            )


            val dateStyle =
                PluginManager.getTheme()?.toComposeTextStyle("time")
                    ?: MaterialTheme.typography.bodyMedium

            Text(
                text = "time test",
                style = dateStyle
            )

            Text(
                text = "Default test",
                style = PluginManager.getTheme()?.toComposeTextStyle("date") ?:MaterialTheme.typography.bodyMedium
            )


            Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { onFinished(ModuleResult.Continue) }) {
                    Text("OK")
                }
            }
        }
    }
}



@Composable
fun TestModuleGetCardOverlay(
    transRec: TransRec,
    modifier: Modifier,
    internationalCardReadCount: Int,
    onDismissed: () -> Unit
) {
    val (title, body) = when (transRec.currentState) {
        PayState.GET_CARD ->
            "TestModule - International Card" to
                    ("International card event (TestModule)\n" +
                            "Seen: $internationalCardReadCount time" +
                            if (internationalCardReadCount == 1) "" else "s")
        PayState.CANCELLED,
        PayState.END ->
            "TestModule - Txn Complete" to "Transaction complete popup from TestModule."
        else ->
            "TestModuleImpl" to "TestModule popup UI"
    }

    Box(
        modifier = modifier.fillMaxSize().background(Color(0xCC000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .background(Color(0xFF00695C))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Button(onClick = { onDismissed() }) { Text("OK") }
        }
    }
}