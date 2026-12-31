package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** A field to type in that narrows a list to choose one from. */
@Composable
public fun <T> Combobox(
    options: List<Option<T>>,
    value: T?,
    onValueChange: (T?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    val chosen = options.firstOrNull { it.value == value }
    var typed by remember { mutableStateOf<String?>(null) }
    ComboboxField(
        options = options,
        query = typed ?: chosen?.label.orEmpty(),
        filter = typed.orEmpty(),
        onQueryChange = {
            typed = it
            if (it.isEmpty()) onValueChange(null)
        },
        selected = setOfNotNull(value),
        onPick = {
            typed = null
            onValueChange(it)
        },
        closeOnPick = true,
        onClose = { typed = null },
        label = label,
        modifier = modifier,
        hideLabel = hideLabel,
        hint = hint,
        error = error,
        placeholder = placeholder,
        enabled = enabled,
    )
}

/** A [Combobox] that takes any number, shown as chips. */
@Composable
public fun <T> MultiCombobox(
    options: List<Option<T>>,
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    var typed by remember { mutableStateOf("") }
    ComboboxField(
        options = options,
        query = typed,
        filter = typed,
        onQueryChange = { typed = it },
        selected = selected,
        onPick = {
            typed = ""
            onSelectedChange(if (it in selected) selected - it else selected + it)
        },
        closeOnPick = false,
        onClose = { typed = "" },
        label = label,
        modifier = modifier,
        hideLabel = hideLabel,
        hint = hint,
        error = error,
        placeholder = placeholder,
        enabled = enabled,
        chips = {
            for (option in options.filter { it.value in selected }) {
                Chip(option.label, onRemove = { onSelectedChange(selected - option.value) }, enabled = enabled)
            }
        },
    )
}
