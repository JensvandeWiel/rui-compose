package com.rotaros.rui.components

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.lineStarts

internal class EditorKeys(
    private val controller: EditorController,
    private val focus: FocusManager,
    private val diagnostics: List<Diagnostic>,
    private val onSave: (() -> Unit)?,
    private val onComplete: () -> Unit,
) {
    fun press(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val command = event.isCtrlPressed || event.isMetaPressed
        return if (command) shortcut(event.key) else plain(event)
    }

    private fun shortcut(key: Key): Boolean {
        when (key) {
            Key.S -> onSave?.invoke()
            Key.F -> controller.bar = EditorBar.Find
            Key.H -> controller.bar = EditorBar.Replace
            Key.G -> controller.bar = EditorBar.GoToLine
            Key.Spacebar -> onComplete()
            else -> return false
        }
        return true
    }

    private fun plain(event: KeyEvent): Boolean {
        when (event.key) {
            // Tab moves on to the next control, so the keyboard is never caught in the text.
            Key.Tab -> focus.moveFocus(if (event.isShiftPressed) FocusDirection.Previous else FocusDirection.Next)
            Key.F8 -> nextProblem()
            Key.Escape -> if (controller.bar == EditorBar.None) return false else controller.bar = EditorBar.None
            else -> return false
        }
        return true
    }

    private fun nextProblem() {
        if (diagnostics.isEmpty()) return
        val at = lineStarts(controller.field.text).count { it <= controller.field.selection.min }
        val sorted = diagnostics.sortedBy { it.line }
        controller.goToLine((sorted.firstOrNull { it.line > at } ?: sorted.first()).line)
    }
}
