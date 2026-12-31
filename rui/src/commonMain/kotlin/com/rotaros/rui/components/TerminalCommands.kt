package com.rotaros.rui.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.rotaros.rui.terminal.Completer
import com.rotaros.rui.terminal.Completion
import com.rotaros.rui.terminal.HistoryCursor
import com.rotaros.rui.terminal.addCommand
import com.rotaros.rui.terminal.commonPrefix
import com.rotaros.rui.terminal.complete
import com.rotaros.rui.terminal.stepHistory
import com.rotaros.rui.terminal.wordStart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** What is being typed in a `Terminal`: the line, its history, what could complete it and what runs. */
@Stable
internal class TerminalCommands(
    private val scope: CoroutineScope,
) {
    var field by mutableStateOf(TextFieldValue())
        private set
    var choices by mutableStateOf<List<Completion>>(emptyList())
        private set
    var pending by mutableStateOf(false)
        private set
    var failure by mutableStateOf<String?>(null)
        private set

    var history: List<String> = emptyList()
    var onHistoryChange: (List<String>) -> Unit = {}
    var onSubmit: suspend (String) -> Unit = {}
    var completer: Completer? = null

    private var cursor: HistoryCursor? = null
    private val queue = ArrayDeque<String>()

    fun type(next: TextFieldValue) {
        if (next.text != field.text) choices = emptyList()
        field = next
    }

    private fun put(
        line: String,
        caret: Int = line.length,
    ) {
        choices = emptyList()
        field = TextFieldValue(line, TextRange(caret))
    }

    fun cancel() = put("")

    /** Runs commands one after another, as they were given. */
    fun submit(commands: List<String>) {
        cursor = null
        put("")
        failure = null
        history = commands.fold(history) { all, command -> addCommand(all, command) }
        onHistoryChange(history)
        queue.addAll(commands)
        if (pending) return
        pending = true
        scope.launch {
            try {
                while (queue.isNotEmpty()) run(queue.removeFirst())
            } finally {
                pending = false
            }
        }
    }

    private suspend fun run(command: String) {
        try {
            onSubmit(command)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (
            // Whatever sending a command throws is shown to who typed it.
            @Suppress("TooGenericExceptionCaught") error: Exception,
        ) {
            failure = error.message.orEmpty()
        }
    }

    fun recall(step: Int) {
        val next = stepHistory(history, cursor, field.text, step)
        cursor = next.cursor
        put(next.line)
    }

    fun choose(value: String) {
        val next = complete(field.text, field.selection.start, value)
        put(next.line, next.caret)
    }

    /** Tab: takes the only completion, or what all share and lists them. */
    fun offer() {
        val source = completer ?: return
        val line = field.text
        val caret = field.selection.start
        scope.launch {
            val found = source.complete(line, caret)
            if (field.text != line) return@launch
            val only = found.singleOrNull()
            if (only != null) {
                choose(only.value)
                return@launch
            }
            val start = wordStart(line, caret)
            val shared = commonPrefix(found)
            if (shared.length > caret - start) {
                put(line.substring(0, start) + shared + line.substring(caret), start + shared.length)
            }
            choices = found
        }
    }
}
