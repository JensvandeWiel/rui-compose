package com.rotaros.rui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.theme.rem

/** Any number of a few options. With [selectAll] one box above ticks them all. */
@Composable
public fun <T> CheckboxGroup(
    options: List<Option<T>>,
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    selectAll: String? = null,
) {
    Column(
        modifier.semantics { contentDescription = label },
    ) {
        if (!hideLabel) FieldLabel(label)
        if (selectAll != null) {
            val open = options.filter { it.enabled }.map { it.value }.toSet()
            val all = selected.containsAll(open)
            Checkbox(
                checked = all,
                onCheckedChange = { onSelectedChange(if (it) selected + open else selected - open) },
                label = selectAll,
                enabled = enabled,
                indeterminate = !all && open.any { it in selected },
            )
        }
        Column(Modifier.padding(start = if (selectAll != null) rem(2f) else rem(0f))) {
            for (option in options) {
                Checkbox(
                    checked = option.value in selected,
                    onCheckedChange = {
                        onSelectedChange(if (it) selected + option.value else selected - option.value)
                    },
                    label = option.label,
                    hint = option.hint,
                    enabled = enabled && option.enabled,
                )
            }
        }
        GroupFooter(hint, error)
    }
}
