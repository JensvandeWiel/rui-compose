package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.outlineWhen
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.DiagnosticSeverity
import com.rotaros.rui.syntax.Grammar
import com.rotaros.rui.syntax.changedLines
import com.rotaros.rui.syntax.diffLines
import com.rotaros.rui.syntax.rangeOf
import com.rotaros.rui.syntax.revertChange
import com.rotaros.rui.terminal.Completer
import com.rotaros.rui.terminal.Completion
import com.rotaros.rui.terminal.complete
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column as Stack

private const val HEIGHT = 20f

/**
 * A text such as a config file, edited by hand: syntax colours, line numbers, problems, find and replace (Ctrl+F,
 * Ctrl+H), go to line (Ctrl+G), the next problem (F8) and undo. Ctrl+Space asks the [completer], Ctrl+S calls
 * [onSave], and lines that differ from [compareTo] are marked. Tab moves on to the next control. It is 20rem high
 * unless [modifier] says otherwise. [underline] is how problems are marked in the text, and [problemLines] whether
 * the list under it says their line.
 */
@Composable
public fun CodeEditor(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    grammar: Grammar<*>? = null,
    diagnostics: List<Diagnostic> = emptyList(),
    completer: Completer? = null,
    compareTo: String? = null,
    onSave: (() -> Unit)? = null,
    lineNumbers: Boolean = true,
    wrap: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    showChanges: Boolean = false,
    underline: ProblemUnderline = ProblemUnderline.Wavy,
    problemLines: Boolean = true,
) {
    val controller = remember { EditorController(value) }
    controller.onValueChange = onValueChange
    controller.readOnly = readOnly || !enabled
    // A value from outside, such as a reload, takes the place of what is there.
    val outside = remember(value) { value }
    if (controller.field.text != outside) controller.field = controller.field.copy(text = outside)

    var choices by remember { mutableStateOf<List<Completion>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val changed = remember(value, compareTo) { compareTo?.let { changedLines(it, value) }.orEmpty() }
    val look = EditorLook(label, grammar, diagnostics, changed, lineNumbers, wrap, enabled, readOnly, underline)

    fun offer() {
        val asked = completer ?: return
        val text = controller.field.text
        val caret = controller.field.selection.min
        val start = text.lastIndexOf('\n', caret - 1) + 1
        val end = text.indexOf('\n', caret).let { if (it < 0) text.length else it }
        scope.launch { choices = asked.complete(text.substring(start, end), caret - start) }
    }

    fun take(choice: String) {
        val text = controller.field.text
        val caret = controller.field.selection.min
        val start = text.lastIndexOf('\n', caret - 1) + 1
        val done = complete(text.substring(start, caret), caret - start, choice)
        val line = done.line.trimEnd()
        val next = text.substring(0, start) + line + text.substring(caret)
        controller.edit(controller.field.copy(text = next))
        controller.select(start + line.length)
        choices = emptyList()
        focus.requestFocus()
    }

    val keys = EditorKeys(controller, LocalFocusManager.current, diagnostics, onSave, ::offer)
    val colors = RuiTheme.colors
    val colour = remember(grammar, colors) { { lines: List<String> -> colouredBy(grammar, lines, colors) } }
    val invalid = diagnostics.any { it.severity == DiagnosticSeverity.Error }
    val border =
        when {
            invalid -> colors.error
            focused -> colors.accent
            else -> colors.borderStrong
        }
    val ring = focused && LocalFocusVisibility.current.keyboard
    var diffing by remember(showChanges) { mutableStateOf(showChanges) }
    val differs = compareTo != null && compareTo != value
    val diff =
        remember(value, compareTo, diffing) {
            if (diffing && compareTo != null && differs) diffLines(compareTo, value) else null
        }

    // After [modifier], so that a height given there wins.
    FieldFrame(label, modifier.height(rem(HEIGHT)), hideLabel = true) {
        if (!hideLabel || compareTo != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                if (!hideLabel) FieldLabel(label)
                Spacer(Modifier.weight(1f))
                if (compareTo != null) ChangesToggle(diffing, diffing || differs) { diffing = !diffing }
            }
        }
        Stack(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .dimmed(enabled)
                .outlineWhen(ring, Radius.lg)
                .surface(Radius.lg, colors.surfaceRaised, border)
                .clip(Radius.lg)
                .onPreviewKeyEvent { keys.press(it) },
        ) {
            EditorBars(controller)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (loading) {
                    Loading()
                } else if (diff != null) {
                    // Read only: the diff is for checking what will be saved, and taking changes back.
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val viewport = maxWidth
                        ScrollArea(Modifier.fillMaxSize(), ScrollOrientation.Both, label) {
                            val revert = { first: Int -> onValueChange(revertChange(diff, first)) }
                            DiffView(
                                diff,
                                colour,
                                Modifier.widthIn(min = viewport).width(IntrinsicSize.Max),
                                revert.takeUnless { readOnly || !enabled },
                                collapse = true,
                                viewport = viewport,
                            )
                        }
                    }
                } else {
                    // Code reads left to right in every language.
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr,
                    ) {
                        EditorArea(controller, look, source, Modifier.focusRequester(focus))
                    }
                }
            }
            if (choices.isNotEmpty()) Choices(choices, ::take)
            EditorProblems(diagnostics, problemLines) {
                controller.select(rangeOf(it, controller.field.text).first)
                focus.requestFocus()
            }
        }
    }
}

@Composable
private fun Choices(
    choices: List<Completion>,
    onChoose: (String) -> Unit,
) {
    Separator()
    FlowRow(Modifier.padding(rem(0.5f)), horizontalArrangement = Arrangement.spacedBy(rem(0.25f))) {
        for (choice in choices) {
            Button(choice.value, { onChoose(choice.value) }, variant = ButtonVariant.Outline, size = ControlSize.Sm)
        }
    }
}
