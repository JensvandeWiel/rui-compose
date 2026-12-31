package com.rotaros.rui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DurationTest {
    @Test
    fun digitsWithoutAColonReadAsATime() {
        assertEquals(7 * 60 + 30, parseDuration("730"))
        assertEquals(36 * 60 + 15, parseDuration("3615"))
        assertNull(parseDuration("775"))
    }

    @Test
    fun otherNotationsStayAsTheyWere() {
        assertEquals(7 * 60, parseDuration("7"))
        assertEquals(7 * 60 + 30, parseDuration("7:30"))
        assertEquals(7 * 60 + 30, parseDuration("7,5"))
        assertEquals(100 * 60, parseDuration("100.0"))
        assertEquals(120 * 60, parseDuration("120:00"))
    }
}
