package com.rotaros.rui.terminal

/** Adds a command at the end, unless it repeats the last one or is blank. */
public fun addCommand(
    history: List<String>,
    command: String,
    most: Int = 500,
): List<String> =
    if (command.isBlank() || history.lastOrNull() == command) history else (history + command).takeLast(most)

/** Where the user is in the history, with what they had typed before going back. */
public data class HistoryCursor(
    val index: Int,
    val draft: String,
)

public data class HistoryStep(
    val cursor: HistoryCursor?,
    val line: String,
)

/** One step back (-1) or forward (1). Past the newest, the typed line comes back. */
public fun stepHistory(
    history: List<String>,
    cursor: HistoryCursor?,
    line: String,
    step: Int,
): HistoryStep {
    val at = cursor?.index ?: history.size
    val index = (at + step).coerceIn(0, history.size)
    val draft = cursor?.draft ?: line
    return when {
        index == at -> HistoryStep(cursor, line)
        index == history.size -> HistoryStep(null, draft)
        else -> HistoryStep(HistoryCursor(index, draft), history[index])
    }
}

public data class Completion(
    val value: String,
    val hint: String? = null,
)

/** What could complete the word that ends at [caret]. */
public fun interface Completer {
    public suspend fun complete(
        line: String,
        caret: Int,
    ): List<Completion>
}

public data class Completed(
    val line: String,
    val caret: Int,
)

/** Where the word that ends at [caret] starts. */
public fun wordStart(
    line: String,
    caret: Int,
): Int = line.substring(0, caret).indexOfLast { it.isWhitespace() } + 1

/** Puts [value] in place of the word that ends at [caret]. */
public fun complete(
    line: String,
    caret: Int,
    value: String,
): Completed {
    val start = wordStart(line, caret)
    val after = line.substring(caret)
    val space = if (after.startsWith(" ")) "" else " "
    return Completed(line.substring(0, start) + value + space + after, start + value.length + 1)
}

/** The longest beginning all have in common, without minding case. */
public fun commonPrefix(completions: List<Completion>): String {
    var prefix = completions.firstOrNull()?.value.orEmpty()
    for (completion in completions) {
        while (!completion.value.startsWith(prefix, ignoreCase = true)) prefix = prefix.dropLast(1)
    }
    return prefix
}
