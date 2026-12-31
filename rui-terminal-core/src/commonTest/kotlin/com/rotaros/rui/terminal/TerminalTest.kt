package com.rotaros.rui.terminal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TerminalTest {
    @Test
    fun reads_colours_and_leaves_out_other_sequences() {
        assertEquals(
            listOf(Span("a "), Span("red", AnsiColor.Red, true), Span(" b")),
            parseAnsi("a \u001b[1;31mred\u001b[0m b"),
        )
        assertEquals("hi!", stripAnsi("\u001b[2K\u001b]0;title\u0007hi\u001b[38;5;200m!"))
    }

    @Test
    fun buffer_splits_breaks_reads_levels_and_drops_the_oldest() {
        val buffer = LogBuffer(capacity = 10)
        repeat(20) { buffer.append("line $it") }
        buffer.append("one\nERROR two")
        val lines = buffer.lines.value
        assertTrue(lines.size <= 11)
        assertEquals("ERROR two", lines.last().plain)
        assertEquals(LogLevel.Error, lines.last().level)
        assertEquals(21, lines.last().id)
        buffer.clear()
        buffer.append("after")
        assertEquals(
            22,
            buffer.lines.value
                .single()
                .id,
        )
    }

    @Test
    fun query_finds_filters_and_survives_half_a_regex() {
        val buffer = LogBuffer().apply { append("Saved world", "WARN slow", "saved again") }
        val lines = buffer.lines.value
        assertEquals(listOf(0..4), LogQuery("saved").matcher()!!("Saved world"))
        assertEquals(2, LogQuery("saved", onlyMatches = true).filter(lines).size)
        assertEquals(1, LogQuery(levels = setOf(LogLevel.Warning)).filter(lines).size)
        assertNull(LogQuery("(", regex = true).matcher())
    }

    @Test
    fun history_gives_the_typed_line_back() {
        val history = addCommand(addCommand(listOf("a"), "b"), "b")
        assertEquals(listOf("a", "b"), history)
        val back = stepHistory(history, null, "dra", -1)
        assertEquals("b", back.line)
        assertEquals(HistoryStep(null, "dra"), stepHistory(history, back.cursor, back.line, 1))
    }

    @Test
    fun completion_replaces_the_word_at_the_caret() {
        assertEquals(Completed("kick Ada ", 9), complete("kick Ad", 7, "Ada"))
        assertEquals("S", commonPrefix(listOf(Completion("SaveWorld"), Completion("ServerChat"))))
    }

    @Test
    fun a_line_break_at_the_end_is_not_a_second_command() {
        assertEquals(listOf("SaveWorld"), pastedLines("SaveWorld\r\n"))
        assertEquals(listOf("a", "b"), pastedLines("a\nb"))
    }
}
