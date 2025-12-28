package com.linkly.idlescreen.phone.PayApp.plugin

import kotlinx.serialization.json.JsonObject

/**
 * Pure state holder contract. No default getters/setters.
 * BasePlugin will provide backing fields.
 */
interface PluginState {
    var currentVars: JsonObject?

    // IdleScreen / TMS-controlled settings
    var moduleEnabled: Boolean
    var allowLaunch: Boolean
    var allowWidget: Boolean
    var allowBadge: Boolean
    var allowQuickLaunch: Boolean
    var requiresMerchantPassword: Boolean
    var onlyLaunchIfStandalone: Boolean
    var widgetNodeName: String
    var widgetFileName: String

    // UI intent flags (demo/phone)
    var wantsFullScreenUi: Boolean
    var wantsPopupUi: Boolean
}