package com.linkly.idlescreen.phone.plugin

/**
 * Result of a plugin execution.
 *
 * @param interrupt Whether the plugin chain should be interrupted.
 */
enum class ModuleResult(val interrupt: Boolean = false) {
    // --- Interrupting Results ---
    // Will stop further plugins from running
    End(true),
    EndCancel(true),
    // --- Non-Interrupting Results ---
    // Will allow further plugins to run
    Error,
    Continue,
}