package com.linkly.idlescreen.phone.modules.settings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.app.ModuleUI
import com.linkly.idlescreen.phone.plugin.BaseModule
import com.linkly.idlescreen.phone.plugin.PayAppInterface
import com.linkly.idlescreen.phone.plugin.PayAppModuleRegistry
import com.linkly.idlescreen.phone.components.JsonObjectEditor
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

@Composable
fun TmsLogonScreen(onExit: () -> Unit) {
    val modules = PayAppModuleRegistry.modules

    // Helper to compute a stable id per module based on its engine plugin manifest when available
    fun moduleId(module: PayAppInterface, index: Int): String {
        val engine = module.enginePlugin
        return engine?.manifest?.moduleId ?: "module_$index"
    }

    val checkedState = remember(modules) {
        mutableStateMapOf<String, Boolean>().apply {
            modules.forEachIndexed { index, module ->
                val id = moduleId(module, index)
                val engine = module.enginePlugin
                // Start with the moduleEnabled flag when available; fall back to true.
                val enabled = (engine as? BaseModule)?.moduleEnabled ?: true
                put(id, enabled)
            }
        }
    }

    var editingModule by remember { mutableStateOf<BaseModule?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "TMS Logon",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Modules loaded in this terminal:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (modules.isEmpty()) {
                    Text("(No modules loaded)", color = MaterialTheme.colorScheme.onBackground)
                } else {
                    modules.forEachIndexed { index, module ->
                        val id = moduleId(module, index)
                        val engine = module.enginePlugin
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checkedState[id] ?: false,
                                    onCheckedChange = { checked ->
                                        checkedState[id] = checked
                                    }
                                )
                                Text(text = id, color = MaterialTheme.colorScheme.onPrimary)
                            }
                            if (engine != null) {
                                Button(onClick = { editingModule = engine }) {
                                    Text("Edit")
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onExit) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {

                    ModuleUI.resetSecondaryScreen();
                    // On OK: for each module, invoke OnNewConfiguration with a copy
                    // of currentVars, but force the moduleEnabled flag to match
                    // the checkbox state (true if checked, false if not).
                    modules.forEachIndexed { index, module ->
                        val id = moduleId(module, index)
                        val engine = module.enginePlugin ?: return@forEachIndexed
                        val isChecked = checkedState[id] == true

                        val baseVars = engine.currentVars ?: JsonObject(emptyMap())
                        val cfg = buildJsonObject {
                            baseVars.forEach { (k, v) -> put(k, v) }
                            put("moduleEnabled", JsonPrimitive(isChecked))
                            put("enabled", JsonPrimitive(isChecked))
                        }


                        engine.NewConfiguration(cfg)
                    }
                    modules.forEachIndexed { index, module ->
                        val id = moduleId(module, index)
                        val engine = module.enginePlugin ?: return@forEachIndexed
                        engine.onSystemReady()
                    }

                    onExit()
                }) { Text("OK") }
            }
        }

        val moduleBeingEdited = editingModule
        if (moduleBeingEdited != null) {
            AlertDialog(
                onDismissRequest = { editingModule = null },
                title = { Text("Edit vars: ${moduleBeingEdited.manifest.moduleId}") },
                text = {
                    JsonObjectEditor(
                        original = moduleBeingEdited.currentVars,
                        excludeKeys = setOf("moduleEnabled",
                            "allowLaunch", "widgetNodeName", "widgetFileName",
                            "launchName", "firstTimeRun",
                            "onlyLaunchIfStandalone",
                        ),
                        onOk = { newVars ->
                            moduleBeingEdited.saveVars(newVars)
                            editingModule = null
                        },
                        onCancel = { editingModule = null }
                    )
                },
                confirmButton = {},
                dismissButton = {}
            )
        }
    }
}
