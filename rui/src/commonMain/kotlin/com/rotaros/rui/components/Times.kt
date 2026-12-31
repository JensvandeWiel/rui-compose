package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import com.rotaros.rui.terminal.BufferedLine

/** Which lines show their time, and what the filter menu offers to change that. */
internal class Times(
    /** Whether there is a column of times at all. */
    val shown: Boolean,
    val includes: (BufferedLine) -> Boolean,
    val menu: @Composable MenuScope.() -> Unit,
) {
    companion object {
        /** All lines or none, with a checkbox. */
        fun all(
            shown: Boolean,
            label: String,
            onChange: (Boolean) -> Unit,
        ): Times = Times(shown, { shown }) { MenuCheckboxItem(label, shown, onChange) }
    }
}
