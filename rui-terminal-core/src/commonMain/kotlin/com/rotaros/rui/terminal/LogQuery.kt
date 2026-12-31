package com.rotaros.rui.terminal

/** What a log is searched and narrowed by. */
public data class LogQuery(
    val search: String = "",
    val regex: Boolean = false,
    val matchCase: Boolean = false,
    /** Shows only the lines of these levels; empty is all. */
    val levels: Set<LogLevel> = emptySet(),
    /** Shows only the lines the search finds. */
    val onlyMatches: Boolean = false,
)

/** Where [LogQuery.search] is in a text, or null without a search that can run, such as a half typed regex. */
public fun LogQuery.matcher(): ((String) -> List<IntRange>)? {
    if (search.isEmpty()) return null
    val options = if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
    val source = if (regex) search else Regex.escape(search)
    val pattern = runCatching { Regex(source, options) }.getOrNull() ?: return null
    return { text ->
        pattern
            .findAll(text)
            .map { it.range }
            .filterNot { it.isEmpty() }
            .toList()
    }
}

public fun LogQuery.filter(lines: List<BufferedLine>): List<BufferedLine> {
    val find = if (onlyMatches) matcher() else null
    if (levels.isEmpty() && find == null) return lines
    return lines.filter { line ->
        (levels.isEmpty() || line.level in levels) && (find == null || find(line.plain).isNotEmpty())
    }
}
