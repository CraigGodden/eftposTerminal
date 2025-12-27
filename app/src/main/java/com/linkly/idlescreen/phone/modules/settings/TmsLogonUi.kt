package com.linkly.idlescreen.phone.modules.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.plugin.BasePlugin
import com.linkly.idlescreen.phone.PayApp.plugin.PayAppModuleRegistry
import com.linkly.idlescreen.phone.components.JsonObjectEditor
import kotlinx.serialization.json.JsonObject

@Composable
fun TmsLogonScreen(onExit: () -> Unit) {
    val modules = PayAppModuleRegistry.modules

    // Helper to compute a stable id per module based on its engine plugin manifest when available
    fun moduleId(module: com.linkly.idlescreen.phone.PayApp.plugin.PayAppModule, index: Int): String {
        val engine = module.enginePlugin
        return engine?.pluginManifest?.pluginId ?: "module_$index"
    }

    val checkedState = remember(modules) {
        mutableStateMapOf<String, Boolean>().apply {
            modules.forEachIndexed { index, module ->
                put(moduleId(module, index), true)
            }
        }
    }

    var editingModule by remember { mutableStateOf<BasePlugin?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.background,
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
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Modules loaded in this terminal:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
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
                                Text(text = id, color = MaterialTheme.colorScheme.onBackground)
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
                    // On OK: for each checked module, invoke OnNewConfiguration with its vars
                    modules.forEachIndexed { index, module ->
                        val id = moduleId(module, index)
                        if (checkedState[id] == true) {
                            val engine = module.enginePlugin ?: return@forEachIndexed
                            val vars = engine.currentVars ?: JsonObject(emptyMap())
                            engine.onNewConfiguration(vars)
                        }
                    }
                    onExit()
                }) { Text("OK") }
            }
        }

        val moduleBeingEdited = editingModule
        if (moduleBeingEdited != null) {
            AlertDialog(
                onDismissRequest = { editingModule = null },
                title = { Text("Edit vars: ${moduleBeingEdited.pluginManifest.pluginId}") },
                text = {
                    JsonObjectEditor(
                        original = moduleBeingEdited.currentVars,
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
