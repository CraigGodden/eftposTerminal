package com.linkly.idlescreen.phone.plugin

/**
 * Simple model representing a card logo a module wants shown on the Idle screen.
 * Modules don’t need to know how it’s rendered; they just provide icon + optional hint.
 */
data class CardLogo(
    val ownerModuleId: String,
    val icon: String,
    val hint: String? = null
)

