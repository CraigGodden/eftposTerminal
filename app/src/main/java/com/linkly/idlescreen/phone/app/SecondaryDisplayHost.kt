package com.linkly.idlescreen.phone.app

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import androidx.compose.runtime.MutableState
import com.linkly.idlescreen.phone.plugin.PluginManager

/**
 * Owns a [SecondaryDisplayPresentation] for the best available secondary display.
 *
 * This is separate from the "secondary screen" *content* stack (SecondaryScreenController).
 * The controller decides *what* to render (RenderNode). This host decides *where* to render it
 * (the actual Android secondary Display).
 */
class SecondaryDisplayHost(
    private val context: Context,
//    private val idleTheme: IdleScreenLayout,
    private val activeContentState: MutableState<SecondaryScreenContent?>,
  //  private val dispatch: (Action?) -> Unit,
) {
    val idleTheme = PluginManager.getTheme()!!
    // Expose whether an actual external display is available (for debugging / UI fallback).
    var hasExternalDisplay: Boolean = false
        private set

    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var presentation: SecondaryDisplayPresentation? = null

    private val listener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refresh()
        override fun onDisplayRemoved(displayId: Int) = refresh()
        override fun onDisplayChanged(displayId: Int) = refresh()
    }

    fun start() {
        displayManager.registerDisplayListener(listener, mainHandler)
        refresh()
    }

    fun stop() {
        displayManager.unregisterDisplayListener(listener)
        presentation?.dismiss()
        presentation = null
    }

    fun refresh() {
        val display = findSecondaryDisplay()
        hasExternalDisplay = display != null
        Log.d("SecondaryDisplayHost", "refresh: hasExternalDisplay=$hasExternalDisplay")

        if (display == null) {
            presentation?.dismiss()
            presentation = null
            return
        }

        // If we already show a presentation on this display, keep it.
        if (presentation?.display?.displayId == display.displayId && presentation?.isShowing == true) {
            return
        }

        presentation?.dismiss()
        presentation = SecondaryDisplayPresentation(
            context = context,
            display = display,
            idleTheme = idleTheme,
            activeContentState = activeContentState,
            dispatch = PluginManager.dispatch,
        ).also { it.show() }
    }

    private fun findSecondaryDisplay(): Display? {
        // Prefer "presentation" displays.
        val candidates = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        if (candidates.isNotEmpty()) return candidates.first()

        // Fallback: any non-default display.
        return displayManager.getDisplays().firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
    }
}
