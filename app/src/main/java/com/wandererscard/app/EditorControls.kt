package com.wandererscard.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun TextInput(label: String, value: String, modifier: Modifier = Modifier, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true)
}

@Composable
fun LongText(label: String, value: String, minLines: Int = 4, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, modifier = Modifier.fillMaxWidth(), label = { Text(label) }, minLines = minLines)
}

@Composable
fun IntInput(label: String, value: Int, range: IntRange, modifier: Modifier = Modifier, onValue: (Int) -> Unit) {
    var text by remember(label) { mutableStateOf(value.toString()) }
    var focused by remember(label) { mutableStateOf(false) }
    LaunchedEffect(value, focused) { if (!focused) text = value.toString() }
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            if (input.isEmpty() || input.all(Char::isDigit) || (range.first < 0 && input == "-")) {
                text = input
                input.toIntOrNull()?.takeIf { it in range }?.let(onValue)
            }
        },
        modifier = modifier.onFocusChanged { state ->
            if (focused && !state.isFocused) {
                val committed = (text.toIntOrNull() ?: range.first.coerceAtLeast(0)).coerceIn(range)
                text = committed.toString()
                onValue(committed)
            }
            focused = state.isFocused
        },
        label = { Text(label, maxLines = 1) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Composable
fun NumberInput(label: String, value: String, onValue: (String) -> Unit, range: IntRange) {
    OutlinedTextField(value, { input -> if (input.isBlank() || input == "-" || input.toIntOrNull() != null) onValue(input.take(5)) },
        modifier = Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
fun DropdownField(label: String, value: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("$label: $value", modifier = Modifier.weight(1f)) }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false }) }
        }
    }
}

fun <T> List<T>.updated(index: Int, value: T): List<T> = mapIndexed { i, old -> if (i == index) value else old }

