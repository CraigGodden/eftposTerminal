package com.linkly.idlescreen.phone.modules.Cloud2

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.PayState
import com.linkly.idlescreen.phone.PayApp.ReceiptContent
import com.linkly.idlescreen.phone.PayApp.ReceiptFontSize
import com.linkly.idlescreen.phone.PayApp.ReceiptLine
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.modules.Cloud2.ui.Cloud2FullScreen
import com.linkly.idlescreen.phone.plugin.PayAppBaseModule
import com.linkly.idlescreen.phone.plugin.ModuleManifestInterface
import com.linkly.idlescreen.phone.plugin.ModuleResult
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive

class Cloud2 : PayAppBaseModule() {
    override val manifest: ModuleManifestInterface = Cloud2Manifest()

    private var pairingMode: Boolean = true
    // tokenList is stored as a JSON array of strings in currentVars
    private var tokenList: JsonArray = buildJsonArray { }

    override fun onModuleEnabled() {
        debug("Cloud2 onPowerUp --> Start the WebSocket to Cloud2 Server")
        pairingMode = getConfigVar("pairingMode", pairingMode)
        tokenList = getConfigVar("tokenList", tokenList)

    }
    override fun onModuleDisabled() {
        debug("Cloud2 onModuleDisabled --> Stop the WebSocket to Cloud2 Server")
        // if we started a cloud2 WebSocket, stop it...
        // If we were, then we need to reboot?????
    }

    override fun onGetTokenList(): JsonObject? {

        // build your token list and return it.
        return null
    }

    override fun onPowerUp(): ModuleResult {
        return ModuleResult.Continue
    }

    override fun onClientConnect(): ModuleResult {
        debug("Connected to Cloud2")
        return ModuleResult.Continue
    }

    override fun onClientDisconnect(): ModuleResult {
        debug("reconnect to the cloud2 Server?")
        return ModuleResult.Continue
    }

    override fun onTxnStart(transRec: TransRec): ModuleResult {
        if (pairingMode) {
            // Show the Cloud2FullScreen keypad to confirm the amount.
            showScreen { rec, modifier, onResult ->
                Cloud2FullScreen(
                    transRec = rec,
                    modifier = modifier,
                    onFinished = { result, passed ->
                        transRec.markDeclined();
                        transRec.requestedNextState = PayState.PRINTING;
                        if (passed)
                        {
                            debug("Cloud2 onTxnStart --> Pairing Mode Success")
                            transRec.receiptPatch.replaceResult(
                                listOf(
                                ReceiptLine(
                                    ReceiptContent.Text("Cloud2 Pairing Success"),
                                    fontSize = ReceiptFontSize.LARGE
                                )))

                            pairingMode = false;
                            val firstToken = "43434234235tsdgsdfg"
                            // Append the new token as a JsonPrimitive string into the JsonArray
                            tokenList = JsonArray(tokenList + JsonPrimitive(firstToken))
                            // Persist the updated list back into config vars so it survives restarts
                            setConfigVar("tokenList", tokenList)
                            setConfigVar("pairingMode", pairingMode)
                        }
                        else{

                            transRec.receiptPatch.replaceResult(
                                listOf(
                                ReceiptLine(
                                    ReceiptContent.Text("Cloud2 Pairing Failed"),
                                    fontSize = ReceiptFontSize.LARGE
                                )))
                        }
                        // When the screen finishes, pass its ModuleResult back to the engine.
                        onResult(result)
                    }
                )
            }
        }
        return ModuleResult.Continue
    }

    override fun onMpos2Response(mpos2: JsonObject): Pair<JsonObject, Boolean> {
        // add our token to the mpos2 Response here.
        debug("token list is $tokenList")

        // If we're still in pairing mode, do not touch the MPOS2 response.
        if (pairingMode ) {
            return mpos2 to false
        }


        if (tokenList.isEmpty()) {
            tokenList = buildJsonArray { add("123456") }
        }

        // Example: inject the first token into the response JSON under "cloud2Token".
        val firstToken = tokenList[0].jsonPrimitive.content
        val modified = buildJsonObject {
            mpos2.forEach { (k, v) -> put(k, v) }
            put("cloud2Token", JsonPrimitive(firstToken))
        }

        return modified to true
    }

    override fun onHealthMessage(): Map.Entry<String, JsonObject>? {
        val json = buildJsonObject { }
        return buildHealthEntry(json)
    }

    @Composable
    override fun FullScreenDisplay(
        transRec: TransRec,
        modifier: Modifier,
        onFinished: (ModuleResult) -> Unit
    ) {
        val custom = pendingFullScreen
        if (custom != null) {
            pendingFullScreen = null
            custom(transRec, modifier) { result ->
                useNoUi()
                onFinished(result)
            }
        } else {
            onFinished(ModuleResult.Continue)
        }
    }
}