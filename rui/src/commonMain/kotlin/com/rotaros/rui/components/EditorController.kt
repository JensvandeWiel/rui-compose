package com.rotaros.rui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.rotaros.rui.syntax.lineStarts

internal enum class EditorBar { None, Find, Replace, GoToLine }

/** The caret, the search and which bar is open in a `CodeEditor`. */
@Stable
internal class EditorController(
    text: String,
) {
    var field by mutableStateOf(TextFieldValue(text))
    var bar by mutableStateOf(EditorBar.None)
    var search by mutableStateOf("")
    var replacement by mutableStateOf("")
    var matchCase by mutableStateOf(false)

    /** Counts the jumps to another place, so that the editor scrolls there also when it is the same as before. */
    var jumps by mutableStateOf(0)
        private set

    var onValueChange: (String) -> Unit = {}
    var readOnly = false

    fun edit(next: TextFieldValue) {
        val changed = next.text != field.text
        field = next
        if (changed) onValueChange(next.text)
    }

    fun select(
        from: Int,
        to: Int = from,
    ) {
        field = field.copy(selection = TextRange(from, to))
        jumps++
    }

    fun goToLine(line: Int) {
        val starts = lineStarts(field.text)
        select(starts[(line - 1).coerceIn(0, starts.lastIndex)])
    }

    /** Selects the next match after the selection, or the one before it, going round at the ends. */
    fun find(forward: Boolean = true) {
        if (search.isEmpty()) return
        val text = field.text
        val at =
            if (forward) {
                val next = text.indexOf(search, field.selection.max, !matchCase)
                if (next >= 0) next else text.indexOf(search, 0, !matchCase)
            } else {
                val before = field.selection.min - 1
                val previous = if (before < 0) -1 else text.lastIndexOf(search, before, !matchCase)
                if (previous >= 0) previous else text.lastIndexOf(search, ignoreCase = !matchCase)
            }
        if (at >= 0) select(at, at + search.length)
    }

    fun replaceOne() {
        if (readOnly || search.isEmpty()) return
        val selection = field.selection
        val selected = field.text.substring(selection.min, selection.max)
        if (selected.equals(search, !matchCase)) {
            val text = field.text.replaceRange(selection.min, selection.max, replacement)
            edit(TextFieldValue(text, TextRange(selection.min + replacement.length)))
        }
        find()
    }

    fun replaceAll() {
        if (readOnly || search.isEmpty()) return
        val text = field.text.replace(search, replacement, !matchCase)
        edit(TextFieldValue(text, TextRange(field.selection.min.coerceAtMost(text.length))))
    }
}
