package com.rotaros.rui.gallery

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** `./gradlew visual` compares, `./gradlew visualApprove` records. */
class VisualTest {
    @Test
    fun everyPageLooksAsApproved() {
        val folder = File(System.getProperty("vrt.dir"))
        val approve = System.getProperty("vrt.approve").toBoolean()
        val problems = shots().mapNotNull { compare(folder, it.name, render(it), approve) }
        assertEquals(emptyList(), problems, problems.joinToString("\n"))
    }
}
