package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.CodeEditor
import com.rotaros.rui.components.LogView
import com.rotaros.rui.components.ProblemUnderline
import com.rotaros.rui.components.PromptPosition
import com.rotaros.rui.components.Terminal
import com.rotaros.rui.components.TerminalTimestamps
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.DiagnosticSeverity
import com.rotaros.rui.syntax.IniGrammar
import com.rotaros.rui.terminal.LogBuffer

private val lineNumbers = Control.Flag("lineNumbers")
private val timestamps = Control.Flag("timestamps")
private val pagination = Control.Flag("pagination")

private fun serverLog() =
    LogBuffer().apply {
        append("Server starting", "\u001b[32mWorld loaded\u001b[0m in 12 s", "WARN: the save took 4 s")
        append((1..120).map { "Tick $it" }.joinToString("\n"))
        append("ERROR: connection lost")
    }

private const val SAVED = "[ServerSettings]\n; Rates\nXPMultiplier=2.0\nServerPassword=\"secret\"\n"
private const val EDITED = "[ServerSettings]\n; Rates\nXPMultiplier=3.0\nServerPassword=\"secret\"\n"

private val logView =
    Page(
        "LogView",
        "Data",
        listOf(lineNumbers, timestamps, pagination),
        code = {
            "val lines = remember { LogBuffer() }\n\n" +
                call(
                    "LogView",
                    "lines",
                    "\"Server log\"",
                    it.argument(lineNumbers),
                    it.argument(timestamps),
                    it.argument(pagination),
                )
        },
    ) {
        val lines = remember { serverLog() }
        LogView(
            lines,
            "Server log",
            lineNumbers = it[lineNumbers],
            timestamps = it[timestamps],
            pagination = it[pagination],
        )
    }

private val pinned = Control.Flag("pinned prompt")

private val stamps = Control.Choice("timestamps", TerminalTimestamps.entries, TerminalTimestamps.None)

private val terminal =
    Page(
        "Terminal",
        "Data",
        listOf(pinned, stamps),
        code = { "val lines = remember { LogBuffer() }\n\nTerminal(lines, \"Console\", { lines.append(it) })" },
    ) {
        val lines = remember { LogBuffer().apply { append("Type a command and press Enter.") } }
        Terminal(
            lines,
            "Console",
            { command -> lines.append("Done: $command") },
            timestamps = it[stamps],
            promptPosition = if (it[pinned]) PromptPosition.Bottom else PromptPosition.Inline,
        )
    }

private val straight = Control.Flag("straight underline")
private val problemLines = Control.Flag("problemLines", true)

private val codeEditor =
    Page(
        "CodeEditor",
        "Forms",
        listOf(straight, problemLines),
        code = {
            "var text by remember { mutableStateOf(\"\") }\n\n" +
                "CodeEditor(text, { text = it }, \"Game.ini\", grammar = IniGrammar)"
        },
    ) {
        var text by remember { mutableStateOf(EDITED) }
        CodeEditor(
            text,
            { value -> text = value },
            "Game.ini",
            grammar = IniGrammar,
            compareTo = SAVED,
            underline = if (it[straight]) ProblemUnderline.Straight else ProblemUnderline.Wavy,
            problemLines = it[problemLines],
            diagnostics = listOf(Diagnostic(4, "The password is in plain text", DiagnosticSeverity.Warning)),
        )
    }

val consolePages = listOf(logView, terminal, codeEditor)
