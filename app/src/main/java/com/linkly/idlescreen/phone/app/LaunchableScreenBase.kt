package com.linkly.idlescreen.phone.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.LocalTheme


//---- This class is mostly a wrapper that launchable Screens can use
// - It uses the base class and just passes it the Launchable theme to use.
// - The callback to draw tells the app width and height that it gets on this terminal
// - The app should use this to draw its content appropriately
class LaunchableScreenBase(
): ScreenBase() {

    init{
//         addToRenderList(ScreenSection.FOOTER, renderer = { section, m, w, h ->
//
//             // We could draw a default footer here if we wanted to. (if the theme defined one)
//         })
//         addToRenderList(ScreenSection.HEADER, renderer = { section, m, w, h ->
//
//             // We could draw a default footer here if we wanted to. (if the theme defined one)
//         }
//         )
//        }
    }

    // Do we hide the sections we don't want here?
    // Do we implement a system-wide Footer and/or Header?


    @Composable
    fun RenderBody(modifier: Modifier = Modifier, onCancel: () -> Unit) {
        val screenStyle = LocalTheme.current.style.launchableScreen
        RenderScreenBody(
            screenStyle = screenStyle,
            modifier = modifier,
            onCancel = onCancel
        )
    }
}
