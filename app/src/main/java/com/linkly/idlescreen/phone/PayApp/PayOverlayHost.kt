package com.linkly.idlescreen.phone.PayApp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.PayApp.screens.PowerUpScreen
import com.linkly.idlescreen.phone.plugin.PluginUiLaunchable
import com.linkly.idlescreen.phone.plugin.PluginUiShowScreen


sealed interface PayScreen {
    data object Hidden : PayScreen

    data class PowerUp(
        val transRec: TransRec,
        val isComplete: Boolean = false
    ) : PayScreen

    data class PluginFullScreen(
        val screens: List<com.linkly.idlescreen.phone.plugin.PluginUiShowScreen>
    ) : PayScreen

    data class ModuleLaunchable(
        val appId: String,
        val launchable: PluginUiLaunchable
    ) : PayScreen

    data class ModuleScreen(
        val screen: PluginUiShowScreen
    ) : PayScreen

    // Add more screens as you migrate:
    // data class SaleEntry(...)
    // data class Processing(...)
}

@Composable
fun PayOverlayHost(
    screen: PayScreen,
    controller: PayAppController,
    modifier: Modifier = Modifier
) {

    val onEvent: (PayUiEvent) -> Unit = { controller.onUiEvent(it) }

    // Single host entry point. No Idle \`if\` chain; only this host knows how to render screens.
    when (screen) {
        PayScreen.Hidden -> Unit

        is PayScreen.PowerUp -> {
            val (nextResult, nextState) = PowerUpScreen(
                transRec = screen.transRec,
                isComplete = screen.isComplete,
                modifier = modifier.fillMaxSize(),
                onEvent = onEvent
            )

            LaunchedEffect(nextResult, nextState) {
                if (nextResult == NextStateResult.STATE && nextState == PayState.END) {
                    controller.finish()
                }
            }
        }
        is PayScreen.ModuleScreen -> {
            ModuleShowScreenHost(
                screen = screen.screen,
                modifier = modifier.fillMaxSize(),
                onFinished = { controller.onModuleUiExited() },
                onCancelled = { controller.onModuleUiExited() }
            )
        }
        is PayScreen.ModuleLaunchable -> {
            screen.launchable.Content(
                modifier = modifier.fillMaxSize(),
                onExit = { controller.onModuleUiExited() }
            )
        }

        is PayScreen.PluginFullScreen -> {
            PluginFullScreenHost(
                screens = screen.screens,
                modifier = modifier.fillMaxSize(),
                onFinished = { onEvent(PayUiEvent.Finished) },
                onCancelled = { onEvent(PayUiEvent.CancelPressed) }
            )
        }
        else -> {}
    }
}
@Composable
private fun ModuleShowScreenHost(
    screen: PluginUiShowScreen,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit,
    onCancelled: () -> Unit
) {
    screen.Content(
        modifier = modifier,
        onExit = { ok -> if (ok) onFinished() else onCancelled() }
    )
}

@Composable
private fun PluginFullScreenHost(
    screens: List<PluginUiShowScreen>,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit,
    onCancelled: () -> Unit
) {
    val first = screens.firstOrNull() ?: run {
        onFinished()
        return
    }

    // TODO: Render `first` using whatever plugin UI renderer you already have.
    // The important bit is: call `onFinished()` or `onCancelled()` when the plugin signals completion.
    //
    // Example placeholders:
    // PluginUiRenderer(screen = first, modifier = modifier, onDone = onFinished, onCancel = onCancelled)

    onFinished() // replace with real rendering + callbacks
}