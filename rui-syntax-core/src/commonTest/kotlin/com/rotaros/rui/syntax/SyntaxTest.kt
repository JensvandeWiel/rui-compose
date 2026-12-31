package com.rotaros.rui.syntax

import kotlin.test.Test
import kotlin.test.assertEquals

class SyntaxTest {
    private fun coloured(line: String) =
        IniGrammar.tokenize(line, Unit).tokens.map { "${it.kind}:${line.substring(it.start, it.end)}" }

    @Test
    fun colours_a_struct_value() {
        assertEquals(
            listOf(
                "Function:A[0]",
                "Punctuation:=",
                "Punctuation:(",
                "Function:Name",
                "Punctuation:=",
                "Text:\"x\"",
                "Punctuation:,",
                "Function:On",
                "Punctuation:=",
                "Keyword:True",
                "Punctuation:)",
            ),
            coloured("A[0]=(Name=\"x\",On=True)"),
        )
    }

    @Test
    fun colours_sections_and_comments() {
        assertEquals(listOf("Keyword:[ServerSettings]"), coloured("[ServerSettings]"))
        assertEquals(listOf("Comment:; note=1"), coloured("; note=1"))
    }

    @Test
    fun marks_what_changed_and_not_what_moved_down() {
        assertEquals(setOf(2, 4), changedLines("a\nb\nc", "a\nx\nb\nC"))
        assertEquals(emptySet(), changedLines("a\nb", "a\nb"))
    }

    @Test
    fun takes_one_change_back() {
        val diff = diffLines("a\nb\nc", "A\nb\nC")
        assertEquals("a\nb\nC", revertChange(diff, 0))
    }
}
