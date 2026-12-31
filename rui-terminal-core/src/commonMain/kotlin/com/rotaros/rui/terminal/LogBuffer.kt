package com.rotaros.rui.terminal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

public enum class LogLevel { Debug, Info, Success, Warning, Error }

private fun words(pattern: String) = Regex("""\b($pattern)\b""", RegexOption.IGNORE_CASE)

// The worst first, so that "info: failed to save" is an error.
private val levels =
    listOf(
        LogLevel.Error to words("error|fatal|exception|failed|critical"),
        LogLevel.Warning to words("warn|warning"),
        LogLevel.Success to words("success|succeeded"),
        LogLevel.Debug to words("debug|trace|verbose"),
        LogLevel.Info to words("info|notice"),
    )

/** The level a line names itself, when its source gives none. */
public fun levelOf(text: String): LogLevel? = levels.firstOrNull { it.second.containsMatchIn(text) }?.first

public data class LogLine(
    val text: String,
    val level: LogLevel? = null,
    /** Shown before the line with `timestamps`, as given. */
    val time: String? = null,
    /** A command that was typed, as against what answers it. */
    val command: Boolean = false,
)

public data class BufferedLine(
    /** Counts on from 0 and never repeats, also after old lines are dropped. */
    val id: Long,
    val line: LogLine,
    val spans: List<Span>,
    /** The text without escape codes, for search and copy. */
    val plain: String,
    val level: LogLevel?,
)

private const val SLACK = 10

/** The time of day as `13:05:09`, always as wide. */
private fun timeNow(): String {
    val time =
        Clock.System
            .now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .time
    return listOf(time.hour, time.minute, time.second).joinToString(":") { it.toString().padStart(2, '0') }
}

/**
 * The lines of a `LogView` or `Terminal`, kept up to [capacity]. Append from any thread; [lines] holds what there
 * is now.
 */
public class LogBuffer(
    private val capacity: Int = 100_000,
    /** Gives a line without a time the moment it came in. Turn off for a log read from a file. */
    private val stamp: Boolean = true,
) {
    private var next = 0L
    private val state = MutableStateFlow<List<BufferedLine>>(emptyList())

    public val lines: StateFlow<List<BufferedLine>> = state.asStateFlow()

    /** Text with line breaks becomes several lines. */
    public fun append(vararg added: LogLine) {
        append(added.asList())
    }

    public fun append(vararg added: String) {
        append(added.map { LogLine(it) })
    }

    public fun append(added: List<LogLine>) {
        if (added.isEmpty()) return
        val now = if (stamp) timeNow() else null
        state.update { old ->
            var id = old.lastOrNull()?.id?.plus(1) ?: next
            val new =
                added.flatMap { line ->
                    line.text.split(Regex("\r?\n")).map { text ->
                        val spans = parseAnsi(text)
                        val plain = spans.joinToString("") { it.text }
                        BufferedLine(
                            id++,
                            line.copy(text = text, time = line.time ?: now),
                            spans,
                            plain,
                            line.level ?: levelOf(plain),
                        )
                    }
                }
            val all = old + new
            // Some slack, so that not every line has the list cut again.
            if (all.size > capacity + capacity / SLACK) all.takeLast(capacity) else all
        }
    }

    public fun clear() {
        state.update {
            next = it.lastOrNull()?.id?.plus(1) ?: next
            emptyList()
        }
    }
}
