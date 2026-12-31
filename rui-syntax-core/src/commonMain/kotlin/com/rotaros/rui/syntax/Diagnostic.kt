package com.rotaros.rui.syntax

public enum class DiagnosticSeverity { Error, Warning, Info }

/** Something wrong in a text. Lines and columns count from 1; without a [length] it runs to the end of the line. */
public data class Diagnostic(
    val line: Int,
    val message: String,
    val severity: DiagnosticSeverity = DiagnosticSeverity.Error,
    val column: Int = 1,
    val length: Int? = null,
)

/** Where [diagnostic] is in [text], as the offsets from and up to which it goes. */
public fun rangeOf(
    diagnostic: Diagnostic,
    text: String,
): Pair<Int, Int> {
    val starts = lineStarts(text)
    val line = (diagnostic.line - 1).coerceIn(0, starts.lastIndex)
    val end = if (line == starts.lastIndex) text.length else starts[line + 1] - 1
    val from = (starts[line] + diagnostic.column - 1).coerceIn(starts[line], end)
    val to = diagnostic.length?.let { (from + it).coerceAtMost(end) } ?: end
    return from to to
}

/** The offset at which each line of [text] starts. */
public fun lineStarts(text: String): List<Int> =
    buildList {
        add(0)
        text.forEachIndexed { index, character -> if (character == '\n') add(index + 1) }
    }
