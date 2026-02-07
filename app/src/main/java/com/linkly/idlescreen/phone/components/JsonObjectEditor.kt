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

internal enum class FieldType(val label: String) {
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
    excludeKeys: Set<String> = emptySet(),
    onOk: (JsonObject) -> Unit,
    onCancel: () -> Unit
) {
    LaunchedEffect(original) {
        Log.d("JsonObjectEditor", "original vars = ${original?.toString() ?: "<null>"}")
    }

    val baseObject = original ?: JsonObject(emptyMap())

    // Preserve excluded (hidden) entries so they are not lost on save.
    val excludedEntries: Map<String, JsonElement> = remember(baseObject, excludeKeys) {
        baseObject.entries
            .asSequence()
            .filter { (k, _) -> excludeKeys.contains(k) }
            .associate { it.toPair() }
    }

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
            baseObject.entries
                .filterNot { (k, _) -> excludeKeys.contains(k) }
                .map { (k, v) ->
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
            // First, put excluded keys back exactly as-is.
            excludedEntries.forEach { (k, v) -> put(k, v) }

            // Then, overlay edited values (last wins if duplicate keys).
            for (f in fields) {
                if (f.key.isBlank()) continue
                // If a user types an excluded key name into a new row, ignore it (don't allow editing excluded keys).
                if (excludeKeys.contains(f.key)) continue

                val elem = validateAndConvert(f) ?: continue
                put(f.key, elem)
            }
        }

        return JsonObject(map)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var arrayEditIndex by remember { mutableStateOf<Int?>(null) }

    fun openArrayEditor(index: Int) {
        arrayEditIndex = index
    }

    fun closeArrayEditor() {
        arrayEditIndex = null
    }

    arrayEditIndex?.let { idx ->
        val field = fields.getOrNull(idx)
        if (field != null) {
            // Parse current field value into a JsonArray when possible.
            val initialArray: JsonArray = run {
                val raw = field.rawValue.trim()
                if (raw.isBlank()) return@run JsonArray(emptyList())
                try {
                    (Json.parseToJsonElement(raw) as? JsonArray) ?: JsonArray(emptyList())
                } catch (_: Throwable) {
                    JsonArray(emptyList())
                }
            }

            JsonArrayEditorDialog(
                title = "Edit '${field.key}'",
                initial = initialArray,
                onCancel = { closeArrayEditor() },
                onOk = { updated ->
                    updateField(idx) { it.copy(rawValue = updated.toString(), error = null) }
                    closeArrayEditor()
                }
            )
        }
    }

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

                                            FieldType.OBJECT -> {
                                                OutlinedTextField(
                                                    value = field.rawValue,
                                                    onValueChange = { newVal ->
                                                        updateField(index) {
                                                            it.copy(rawValue = newVal, error = null)
                                                        }
                                                    },
                                                    label = null,
                                                    placeholder = { Text("JSON object") },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 80.dp)
                                                )
                                            }

                                            FieldType.ARRAY -> {
                                                // Compact: show a button to open a full editor, plus a preview.
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Text(
                                                            text = "Array",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                        TextButton(onClick = { openArrayEditor(index) }) {
                                                            Text("Edit")
                                                        }
                                                    }
                                                    OutlinedTextField(
                                                        value = field.rawValue,
                                                        onValueChange = { newVal ->
                                                            updateField(index) { it.copy(rawValue = newVal, error = null) }
                                                        },
                                                        label = null,
                                                        placeholder = { Text("[ ... ]") },
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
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

internal fun inferElementType(v: JsonElement): FieldType {
    return when (v) {
        is JsonNull -> FieldType.NULL
        is JsonObject -> FieldType.OBJECT
        is JsonArray -> FieldType.ARRAY
        is JsonPrimitive -> {
            if (v.isString) return FieldType.STRING
            val content = v.content
            when {
                content.equals("true", true) || content.equals("false", true) -> FieldType.BOOLEAN
                content.toIntOrNull() != null -> FieldType.INT
                content.toLongOrNull() != null -> FieldType.LONG
                content.toDoubleOrNull() != null -> FieldType.DOUBLE
                else -> FieldType.STRING
            }
        }
    }
}

internal fun elementToRaw(type: FieldType, v: JsonElement): String {
    return when (type) {
        FieldType.STRING -> (v as? JsonPrimitive)?.contentOrNull ?: v.toString().trim('"')
        FieldType.BOOLEAN, FieldType.INT, FieldType.LONG, FieldType.DOUBLE -> (v as? JsonPrimitive)?.contentOrNull ?: v.toString()
        FieldType.NULL -> ""
        FieldType.OBJECT, FieldType.ARRAY -> v.toString()
    }
}

internal fun rawToElement(type: FieldType, rawValue: String): JsonElement? {
    val raw = rawValue.trim()
    return try {
        when (type) {
            FieldType.STRING -> JsonPrimitive(rawValue) // preserve exact
            FieldType.BOOLEAN -> {
                val b = raw.lowercase()
                if (b != "true" && b != "false") return null
                JsonPrimitive(b == "true")
            }
            FieldType.INT -> JsonPrimitive(raw.toInt())
            FieldType.LONG -> JsonPrimitive(raw.toLong())
            FieldType.DOUBLE -> JsonPrimitive(raw.toDouble())
            FieldType.NULL -> JsonNull
            FieldType.OBJECT -> {
                val parsed = Json.parseToJsonElement(raw)
                if (parsed is JsonObject) parsed else null
            }
            FieldType.ARRAY -> {
                val parsed = Json.parseToJsonElement(raw)
                if (parsed is JsonArray) parsed else null
            }
        }
    } catch (_: Throwable) {
        null
    }
}

@Composable
internal fun JsonArrayEditorDialog(
    title: String,
    initial: JsonArray,
    onCancel: () -> Unit,
    onOk: (JsonArray) -> Unit,
) {
    var elements by remember(initial) { mutableStateOf(initial.toList()) }

    // Element editing state
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var editType by remember { mutableStateOf(FieldType.STRING) }
    var editRaw by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf<String?>(null) }

    // Nested editor state for object/array elements
    var nestedObject by remember { mutableStateOf<JsonObject?>(null) }
    var nestedArray by remember { mutableStateOf<JsonArray?>(null) }

    fun openEdit(i: Int) {
        val elem = elements[i]
        val t = inferElementType(elem)
        editIndex = i
        editType = t
        editRaw = elementToRaw(t, elem)
        editError = null

        // Reset nested states for safety when switching items.
        nestedObject = null
        nestedArray = null
    }

    fun closeEdit() {
        editIndex = null
        editError = null
        editRaw = ""
    }

    fun commitEdit() {
        val i = editIndex ?: return
        val parsed = rawToElement(editType, editRaw)
        if (parsed == null) {
            editError = "Invalid value for ${editType.label}"
            return
        }
        elements = elements.toMutableList().also { it[i] = parsed }
        closeEdit()
    }

    // Nested editors (object/array)
    nestedObject?.let { obj ->
        AlertDialog(
            onDismissRequest = { nestedObject = null },
            title = { Text("Edit object") },
            text = {
                Box(Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 520.dp)) {
                    JsonObjectEditor(
                        original = obj,
                        excludeKeys = emptySet(),
                        onOk = { updated ->
                            val i = editIndex
                            if (i != null) {
                                elements = elements.toMutableList().also { it[i] = updated }
                                // Keep raw text in sync so the typed editor's Save works too.
                                editRaw = updated.toString()
                            }
                            nestedObject = null
                        },
                        onCancel = { nestedObject = null }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }

    nestedArray?.let { arr ->
        JsonArrayEditorDialog(
            title = "Edit array",
            initial = arr,
            onCancel = { nestedArray = null },
            onOk = { updated ->
                val i = editIndex
                if (i != null) {
                    elements = elements.toMutableList().also { it[i] = updated }
                    editRaw = updated.toString()
                }
                nestedArray = null
            }
        )
    }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                editIndex?.let { i ->
                    // ----- Element edit mode -----
                    Text(text = "Element #$i", style = MaterialTheme.typography.labelMedium)

                    // Type picker
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) {
                            Text(editType.label)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            FieldType.values().forEach { ft ->
                                if (ft == FieldType.OBJECT || ft == FieldType.ARRAY) {
                                    // allowed, but opened via dedicated editor buttons
                                }
                                DropdownMenuItem(
                                    text = { Text(ft.label) },
                                    onClick = {
                                        expanded = false
                                        editType = ft
                                        // Reset raw value for the new type
                                        editRaw = when (ft) {
                                            FieldType.STRING -> ""
                                            FieldType.BOOLEAN -> "false"
                                            FieldType.INT, FieldType.LONG, FieldType.DOUBLE -> "0"
                                            FieldType.NULL -> ""
                                            FieldType.OBJECT -> "{}"
                                            FieldType.ARRAY -> "[]"
                                        }
                                        editError = null
                                    }
                                )
                            }
                        }
                    }

                    when (editType) {
                        FieldType.BOOLEAN -> {
                            val checked = editRaw.trim().equals("true", true)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = checked,
                                    onCheckedChange = { on ->
                                        editRaw = on.toString()
                                        editError = null
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (checked) "true" else "false")
                            }
                        }

                        FieldType.INT, FieldType.LONG, FieldType.DOUBLE -> {
                            val keyboardType = if (editType == FieldType.DOUBLE) KeyboardType.Decimal else KeyboardType.Number
                            OutlinedTextField(
                                value = editRaw,
                                onValueChange = { editRaw = it; editError = null },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                                singleLine = true,
                                placeholder = { Text("value") }
                            )
                        }

                        FieldType.NULL -> {
                            Text("null", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        FieldType.OBJECT -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val i2 = editIndex
                                    if (i2 != null) {
                                        val existing = elements[i2] as? JsonObject

                                        // If the current element is still represented as raw JSON text, parse it.
                                        val parsedFromRaw = try {
                                            (Json.parseToJsonElement(editRaw.trim()) as? JsonObject)
                                        } catch (_: Throwable) {
                                            null
                                        }

                                        nestedObject = existing ?: parsedFromRaw ?: JsonObject(emptyMap())
                                    }
                                }) {
                                    Text("Edit object")
                                }
                                OutlinedButton(onClick = {
                                    // Raw JSON mode is always available via the text field.
                                }) { Text("Raw") }
                            }
                            OutlinedTextField(
                                value = editRaw,
                                onValueChange = { editRaw = it; editError = null },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                                placeholder = { Text("{ ... }") }
                            )
                        }

                        FieldType.ARRAY -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val i2 = editIndex
                                    if (i2 != null) {
                                        val existing = elements[i2] as? JsonArray

                                        val parsedFromRaw = try {
                                            (Json.parseToJsonElement(editRaw.trim()) as? JsonArray)
                                        } catch (_: Throwable) {
                                            null
                                        }

                                        nestedArray = existing ?: parsedFromRaw ?: JsonArray(emptyList())
                                    }
                                }) {
                                    Text("Edit array")
                                }
                                OutlinedButton(onClick = {
                                    // Raw JSON mode is always available via the text field.
                                }) { Text("Raw") }
                            }
                            OutlinedTextField(
                                value = editRaw,
                                onValueChange = { editRaw = it; editError = null },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                                placeholder = { Text("[ ... ]") }
                            )
                        }

                        FieldType.STRING -> {
                            OutlinedTextField(
                                value = editRaw,
                                onValueChange = { editRaw = it; editError = null },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = false,
                                placeholder = { Text("text") }
                            )
                        }
                    }

                    editError?.let { err ->
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { closeEdit() }) { Text("Back") }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { commitEdit() }) { Text("Save") }
                    }
                } ?: run {
                    // ----- List mode -----
                    elements.forEachIndexed { idx, elem ->
                        val et = inferElementType(elem)
                        val preview = when (et) {
                            FieldType.STRING -> (elem as? JsonPrimitive)?.contentOrNull ?: elem.toString()
                            FieldType.BOOLEAN, FieldType.INT, FieldType.LONG, FieldType.DOUBLE -> (elem as? JsonPrimitive)?.contentOrNull ?: elem.toString()
                            FieldType.NULL -> "null"
                            FieldType.OBJECT -> "{…}"
                            FieldType.ARRAY -> "[…]"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "#${idx}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.widthIn(min = 28.dp)
                                )

                                Text(
                                    text = "${et.label}: $preview",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )

                                TextButton(onClick = { openEdit(idx) }) { Text("Edit") }
                                TextButton(onClick = {
                                    elements = elements.toMutableList().also { it.removeAt(idx) }
                                }) { Text("Delete") }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            elements = elements + JsonNull
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add element")
                    }
                }
            }
        },
        confirmButton = {
            if (editIndex == null) {
                TextButton(onClick = { onOk(JsonArray(elements)) }) { Text("OK") }
            }
        },
        dismissButton = {
            if (editIndex == null) {
                TextButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    )
}
