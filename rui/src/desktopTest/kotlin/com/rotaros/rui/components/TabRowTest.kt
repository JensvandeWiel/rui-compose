package com.rotaros.rui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class TabRowTest {
    @Test
    fun shortLabelsGetOneWidth() {
        assertEquals(listOf(50, 50, 50, 50), tabWidths(listOf(30, 40, 20, 50), 200))
    }

    @Test
    fun aLongLabelTakesFromTheShortOnes() {
        assertEquals(listOf(40, 80, 40, 40), tabWidths(listOf(30, 80, 20, 30), 200))
    }

    @Test
    fun widthsNeverPassTheRoom() {
        assertEquals(100, tabWidths(listOf(90, 90), 100).sum())
    }
}
