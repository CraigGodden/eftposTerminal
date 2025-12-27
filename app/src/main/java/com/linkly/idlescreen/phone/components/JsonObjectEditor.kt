package com.linkly.idlescreen.phone.components

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.*

private enum class FieldType(val label: String) {
    STRING("String"),
    BOOLEAN("Boolean"),
    INT("Int"),
    LONG("Long"),
    DOUBLE("Double"),
    NULL("Null"),
    OBJECT("Object (JSON)"),
    ARRAY("Array (JSON)")
}

private data class EditableField(
    val id: Int,
    val originalKey: String,
    var key: String,
    var type: FieldType,
    var rawValue: String,
    var error: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JsonObjectEditor(
    original: JsonObject?,
    onOk: (JsonObject) -> Unit,
    onCancel: () -> Unit
) {
    LaunchedEffect(original) {
        Log.d("JsonObjectEditor", "original vars = ${original?.toString() ?: "<null>"}")
    }

    val baseObject = original ?: JsonObject(emptyMap())

    // Stable IDs for Compose
    var nextId by remember(baseObject) { mutableStateOf(0) }

    fun inferTypeAndRaw(v: JsonElement): Pair<FieldType, String> {
        return when (v) {
            is JsonNull -> FieldType.NULL to ""
            is JsonObject -> FieldType.OBJECT to v.toString()
            is JsonArray -> FieldType.ARRAY to v.toString()
            is JsonPrimitive -> {
                if (v.isString) {
                    FieldType.STRING to v.content
                } else {
                    // Not string: could be boolean or number
                    val content = v.content
                    when {
                        content.equals("true", true) || content.equals("false", true) ->
                            FieldType.BOOLEAN to content.lowercase()

                        // Heuristics: prefer Int if it parses cleanly, else Long, else Double
                        content.toIntOrNull() != null -> FieldType.INT to content
                        content.toLongOrNull() != null -> FieldType.LONG to content
                        content.toDoubleOrNull() != null -> FieldType.DOUBLE to content
                        else -> FieldType.STRING to content // fallback
                    }
                }
            }
            else -> FieldType.STRING to v.toString()
        }
    }

    var fields by remember(baseObject) {
        mutableStateOf(
            baseObject.entries.map { (k, v) ->
                val (t, raw) = inferTypeAndRaw(v)
                EditableField(
                    id = nextId++,
                    originalKey = k,
                    key = k,
                    type = t,
                    rawValue = raw
                )
            }
        )
    }

    fun updateField(index: Int, transform: (EditableField) -> EditableField) {
        fields = fields.toMutableList().also { list ->
            list[index] = transform(list[index])
        }
    }

    fun validateAndConvert(field: EditableField): JsonElement? {
        // Empty key means ignore row
        if (field.key.isBlank()) return null

        val raw = field.rawValue.trim()

        return try {
            when (field.type) {
                FieldType.STRING -> JsonPrimitive(field.rawValue) // keep exact
                FieldType.BOOLEAN -> {
                    val b = raw.lowercase()
                    if (b != "true" && b != "false") {
                        throw IllegalArgumentException("Expected true/false")
                    }
                    JsonPrimitive(b == "true")
                }
                FieldType.INT -> {
                    val v = raw.toIntOrNull() ?: throw IllegalArgumentException("Invalid Int")
                    JsonPrimitive(v)
                }
                FieldType.LONG -> {
                    val v = raw.toLongOrNull() ?: throw IllegalArgumentException("Invalid Long")
                    JsonPrimitive(v)
                }
                FieldType.DOUBLE -> {
                    val v = raw.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid Double")
                    JsonPrimitive(v)
                }
                FieldType.NULL -> JsonNull
                FieldType.OBJECT -> {
                    val parsed = Json.parseToJsonElement(raw)
                    if (parsed !is JsonObject) throw IllegalArgumentException("Expected JSON object")
                    parsed
                }
                FieldType.ARRAY -> {
                    val parsed = Json.parseToJsonElement(raw)
                    if (parsed !is JsonArray) throw IllegalArgumentException("Expected JSON array")
                    parsed
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    fun validateAllAndBuild(): JsonObject? {
        var hasError = false

        val newFields = fields.map { f ->
            if (f.key.isBlank()) {
                f.copy(error = null)
            } else {
                val converted = validateAndConvert(f)
                if (converted == null) {
                    hasError = true
                    f.copy(error = "Invalid value for ${f.type.label}")
                } else {
                    f.copy(error = null)
                }
            }
        }

        fields = newFields

        if (hasError) return null

        val map = buildMap<String, JsonElement> {
            // last wins if duplicate keys
            for (f in fields) {
                if (f.key.isBlank()) continue
                val elem = validateAndConvert(f) ?: continue
                put(f.key, elem)
            }
        }

        return JsonObject(map)
    }

    var showAddDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp, horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = "Edit module vars",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Scrollable field list takes up remaining space
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        fields.forEachIndexed { index, field ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    // Single row: compact key label on the left, value control fills the rest
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = field.key,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.wrapContentWidth()
                                        )

                                        // NEW: simple type selector for newly added fields
                                        if (field.originalKey.isBlank()) {
                                            var expanded by remember { mutableStateOf(false) }
                                            Box {
                                                TextButton(onClick = { expanded = true }) {
                                                    Text(field.type.label)
                                                }
                                                DropdownMenu(
                                                    expanded = expanded,
                                                    onDismissRequest = { expanded = false }
                                                ) {
                                                    FieldType.values().forEach { ft ->
                                                        DropdownMenuItem(
                                                            text = { Text(ft.label) },
                                                            onClick = {
                                                                expanded = false
                                                                updateField(index) {
                                                                    it.copy(type = ft, error = null)
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Value control stretches to consume all remaining horizontal space
                                        when (field.type) {
                                            FieldType.BOOLEAN -> {
                                                val checked = field.rawValue.trim().equals("true", true)
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.Start,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Switch(
                                                        checked = checked,
                                                        onCheckedChange = { on ->
                                                            updateField(index) {
                                                                it.copy(rawValue = on.toString(), error = null)
                                                            }
                                                        }
                                                    )
                                                }
                                            }

                                            FieldType.INT, FieldType.LONG, FieldType.DOUBLE -> {
                                                val keyboardType = when (field.type) {
                                                    FieldType.DOUBLE -> KeyboardType.Decimal
                                                    else -> KeyboardType.Number
                                                }
                                                OutlinedTextField(
                                                    value = field.rawValue,
                                                    onValueChange = { newVal ->
                                                        updateField(index) {
                                                            it.copy(rawValue = newVal, error = null)
                                                        }
                                                    },
                                                    label = null,
                                                    placeholder = { Text("value") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }

                                            FieldType.NULL -> {
                                                Text(
                                                    text = "null",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }

                                            FieldType.OBJECT, FieldType.ARRAY -> {
                                                OutlinedTextField(
                                                    value = field.rawValue,
                                                    onValueChange = { newVal ->
                                                        updateField(index) {
                                                            it.copy(rawValue = newVal, error = null)
                                                        }
                                                    },
                                                    label = null,
                                                    placeholder = { Text("JSON value") },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 80.dp)
                                                )
                                            }

                                            FieldType.STRING -> {
                                                OutlinedTextField(
                                                    value = field.rawValue,
                                                    onValueChange = { newVal ->
                                                        updateField(index) {
                                                            it.copy(rawValue = newVal, error = null)
                                                        }
                                                    },
                                                    label = null,
                                                    placeholder = { Text("value") },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    field.error?.let { err ->
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = err,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(onClick = {
                            showAddDialog = true
                        }) {
                            Text("Add field")
                        }

                        if (showAddDialog) {
                            AddFieldDialog(
                                onConfirm = { name, type ->
                                    val new = EditableField(
                                        id = nextId++,
                                        originalKey = "",
                                        key = name,
                                        type = type,
                                        rawValue = ""
                                    )
                                    fields = fields + new
                                    showAddDialog = false
                                },
                                onCancel = { showAddDialog = false }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onCancel() }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val built = validateAllAndBuild()
                                if (built != null) {
                                    Log.d("JsonObjectEditor", "OK -> $built")
                                    onOk(built)
                                } else {
                                    Log.w("JsonObjectEditor", "Validation failed; not calling onOk")
                                }
                            }) { Text("OK") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddFieldDialog(
    onConfirm: (name: String, type: FieldType) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(FieldType.STRING) }
    var typeMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Add field") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "Type", style = MaterialTheme.typography.labelMedium)

                Box {
                    OutlinedButton(onClick = { typeMenuExpanded = true }) {
                        Text(selectedType.label)
                    }
                    DropdownMenu(
                        expanded = typeMenuExpanded,
                        onDismissRequest = { typeMenuExpanded = false }
                    ) {
                        FieldType.values().forEach { ft ->
                            DropdownMenuItem(
                                text = { Text(ft.label) },
                                onClick = {
                                    selectedType = ft
                                    typeMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), selectedType)
                    }
                }
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        }
    )
}
