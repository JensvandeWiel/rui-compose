package com.rotaros.rui.terminal

public enum class AnsiColor { Black, Red, Green, Yellow, Blue, Magenta, Cyan, White }

/** A piece of a line in one style. */
public data class Span(
    val text: String,
    val color: AnsiColor? = null,
    val bold: Boolean = false,
)

private const val ESC = '\u001b'

// Colour sequences are captured; other control sequences and titles only match, to be left out.
private val sequence = Regex("$ESC(?:\\[([0-9;]*)m|\\[[0-?]*[ -/]*[@-~]|\\][^\u0007$ESC]*(?:\u0007|$ESC\\\\)|.)")

private const val RESET = 0
private const val BOLD = 1
private const val NOT_BOLD = 22
private const val FOREGROUND = 30
private const val BRIGHT = 90
private const val EXTENDED = 38
private const val EXTENDED_BACKGROUND = 48
private const val DEFAULT_COLOUR = 39
private const val INDEXED = 5
private const val TRUE_COLOUR = 2
private const val INDEXED_ARGUMENTS = 2
private const val TRUE_COLOUR_ARGUMENTS = 4

private fun Span.styled(codes: String): Span {
    var next = this
    val list = if (codes.isEmpty()) listOf(RESET) else codes.split(';').map { it.toIntOrNull() ?: RESET }
    var index = 0
    while (index < list.size) {
        when (val code = list[index]) {
            RESET -> next = Span("")
            BOLD -> next = next.copy(bold = true)
            NOT_BOLD -> next = next.copy(bold = false)
            DEFAULT_COLOUR -> next = next.copy(color = null)
            // Colours beyond the eight are skipped, with their arguments.
            EXTENDED, EXTENDED_BACKGROUND ->
                index +=
                    when (list.getOrNull(index + 1)) {
                        INDEXED -> INDEXED_ARGUMENTS
                        TRUE_COLOUR -> TRUE_COLOUR_ARGUMENTS
                        else -> 0
                    }
            else -> {
                val color = AnsiColor.entries.getOrNull(code - FOREGROUND) ?: AnsiColor.entries.getOrNull(code - BRIGHT)
                if (color != null) next = next.copy(color = color)
            }
        }
        index++
    }
    return next
}

/** Splits a line with ANSI escape codes into styled pieces. */
public fun parseAnsi(line: String): List<Span> {
    if (ESC !in line) return listOf(Span(line))
    val spans = mutableListOf<Span>()
    var style = Span("")
    var from = 0
    for (match in sequence.findAll(line)) {
        if (match.range.first > from) spans += style.copy(text = line.substring(from, match.range.first))
        from = match.range.last + 1
        match.groups[1]?.let { style = style.styled(it.value) }
    }
    if (from < line.length) spans += style.copy(text = line.substring(from))
    return spans
}

public fun stripAnsi(line: String): String = parseAnsi(line).joinToString("") { it.text }
