package com.rotaros.rui.gallery

import kotlin.test.Test
import kotlin.test.assertTrue

/** Draws everything once. It needs no approved pictures, so it runs in `check` on every machine. */
class RenderTest {
    @Test
    fun everyPageDraws() {
        for (shot in shots()) assertTrue(render(shot).isNotEmpty(), shot.name)
    }
}
