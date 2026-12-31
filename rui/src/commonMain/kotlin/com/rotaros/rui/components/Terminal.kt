package com.rotaros.rui.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboard
import com.rotaros.rui.foundation.getText
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.terminal.BufferedLine
import com.rotaros.rui.terminal.ClipboardPolicy
import com.rotaros.rui.terminal.Completer
import com.rotaros.rui.terminal.CtrlC
import com.rotaros.rui.terminal.LogBuffer
import com.rotaros.rui.terminal.LogLine
import com.rotaros.rui.terminal.pastedLines
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.launch

private const val HEIGHT = 24f

/** Which lines of a `Terminal` show their time. */
public enum class TerminalTimestamps { None, Commands, Replies, Both }

private fun TerminalTimestamps.includes(line: BufferedLine): Boolean =
    when (this) {
        TerminalTimestamps.None -> false
        TerminalTimestamps.Commands -> line.line.command
        TerminalTimestamps.Replies -> !line.line.command
        TerminalTimestamps.Both -> true
    }

/** Where the command line of a `Terminal` is: under the last line and scrolling with it, or always at the bottom. */
public enum class PromptPosition { Inline, Bottom }

/**
 * A command line under a log: [onSubmit] gets each command, and what it answers is appended to the [buffer] by
 * you. Up and down walk the [history], Tab completes with [completer], and pasting several lines asks first. This is
 * a line terminal, not an emulator of a console program.
 */
@Composable
public fun Terminal(
    buffer: LogBuffer,
    label: String,
    onSubmit: suspend (String) -> Unit,
    modifier: Modifier = Modifier,
    state: LogViewState = rememberLogViewState(),
    prompt: String = "> ",
    history: List<String>? = null,
    onHistoryChange: (List<String>) -> Unit = {},
    completer: Completer? = null,
    clipboard: ClipboardPolicy = ClipboardPolicy.Windows,
    enabled: Boolean = true,
    disabledReason: String? = null,
    wrap: Boolean = true,
    timestamps: TerminalTimestamps = TerminalTimestamps.None,
    onTimestampsChange: (TerminalTimestamps) -> Unit = {},
    promptPosition: PromptPosition = PromptPosition.Inline,
) {
    val scope = rememberCoroutineScope()
    val commands = remember { TerminalCommands(scope) }
    commands.onSubmit = { command ->
        buffer.append(LogLine(prompt + command, command = true))
        onSubmit(command)
    }
    commands.completer = completer
    commands.onHistoryChange = onHistoryChange
    if (history != null) commands.history = history
    var pasted by remember { mutableStateOf<List<String>>(emptyList()) }
    val system = LocalClipboard.current

    fun paste() {
        scope.launch {
            val lines = pastedLines(system.getText() ?: return@launch)
            val field = commands.field
            when {
                lines.size == 1 -> commands.type(field.inserted(lines.single()))
                clipboard.confirmMultiLine -> pasted = lines
                else -> commands.submit(lines.filter { it.isNotBlank() })
            }
        }
    }

    fun keys(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val command = event.isCtrlPressed || event.isMetaPressed
        val pasting = command && event.key == Key.V || event.isShiftPressed && event.key == Key.Insert
        // With text selected, Ctrl+C copies where that is the policy; the field does that itself.
        val cancels =
            command &&
                event.key == Key.C &&
                !event.isShiftPressed &&
                (clipboard.ctrlC == CtrlC.Cancel || commands.field.selection.collapsed)
        if (pasting) paste()
        if (cancels) commands.cancel()
        return pasting || cancels
    }

    val log = RuiTheme.labels.log
    var stamps by remember(timestamps) { mutableStateOf(timestamps) }
    val words = listOf(log.stampNone, log.stampCommands, log.stampReplies, log.stampBoth)
    val times =
        Times(stamps != TerminalTimestamps.None, stamps::includes) {
            MenuRadioGroup(
                TerminalTimestamps.entries.map { Option(it, words[it.ordinal]) },
                stamps,
                {
                    stamps = it
                    onTimestampsChange(it)
                },
                log.timestamps,
            )
        }
    val pinned = promptPosition == PromptPosition.Bottom
    val line: @Composable () -> Unit = {
        TerminalPrompt(commands, label, prompt, pinned, enabled, disabledReason, ::keys)
    }
    LogFrame(
        buffer,
        label,
        state.query,
        { state.query = it },
        state.follow,
        { state.follow = it },
        modifier.height(rem(HEIGHT)),
        wrap,
        false,
        false,
        toolbar = true,
        loading = false,
        empty = log.empty,
        lineCount = false,
        extra = {
            Menu({ open -> IconButton(RuiIcons.Ellipsis, log.more, open::open, size = ControlSize.Sm) }) {
                MenuItem(log.paste, ::paste, enabled = enabled)
                MenuItem(log.clearLog, buffer::clear)
            }
        },
        footer = { if (pinned) line() },
        tail = line.takeUnless { pinned },
        times = times,
    )
    PasteDialog(pasted, { pasted = emptyList() }, commands)
}
