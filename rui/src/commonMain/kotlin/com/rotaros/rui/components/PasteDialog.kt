package com.rotaros.rui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.withNumber

/** The text with [added] in place of the selection. */
internal fun TextFieldValue.inserted(added: String): TextFieldValue {
    val next = text.replaceRange(selection.min, selection.max, added)
    return TextFieldValue(next, TextRange(selection.min + added.length))
}

/** Asks what to do with several pasted lines, so that none runs unseen. */
@Composable
internal fun PasteDialog(
    lines: List<String>,
    onClose: () -> Unit,
    commands: TerminalCommands,
) {
    val labels = RuiTheme.labels
    val log = labels.log
    val filled = lines.filter { it.isNotBlank() }
    val actions: @Composable RowScope.() -> Unit = {
        Button(labels.cancel, onClose, variant = ButtonVariant.Outline)
        Button(
            log.pasteJoin,
            {
                commands.type(commands.field.inserted(filled.joinToString(" ")))
                onClose()
            },
            variant = ButtonVariant.Outline,
        )
        Button(
            log.pasteRun.withNumber(filled.size),
            {
                commands.submit(filled)
                onClose()
            },
            variant = ButtonVariant.Accent,
        )
    }
    Dialog(lines.isNotEmpty(), onClose, log.pasteTitle.withNumber(lines.size), actions = actions) {
        CodeBlock(lines.joinToString("\n"), log.paste, copyable = false)
    }
}
