package com.rotaros.rui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.darkColors
import com.rotaros.rui.theme.lightColors
import java.io.File
import kotlin.test.Test

/** Compares with the pictures of `scripts/react-shots.mjs`. It reports, and does not fail on a difference. */
class ParityTest {
    @Test
    fun matchesReact() {
        val folder = File(System.getProperty("vrt.dir", "build/vrt"))
        val only = System.getProperty("parity.only")?.split(',')
        val report = StringBuilder()
        for (scene in scenes().filter { only == null || it.name in only }) {
            for (theme in listOf("light", "dark")) {
                val name = "${scene.name}-$theme"
                val react = File(folder, "react/$name.png")
                check(react.exists()) { "No picture of $name: run node scripts/react-shots.mjs" }
                val colors = if (theme == "dark") darkColors() else lightColors()
                val shot =
                    Shot(name, scene.width, scene.height) {
                        RuiTheme(colors = colors, reducedMotion = true) {
                            Box(Modifier.fillMaxSize().background(RuiTheme.colors.background)) { scene.content() }
                        }
                    }
                val share = parity(react, render(shot), File(folder, "parity/$name.png"))
                report.appendLine("%5.2f%%  %s".format(share * 100, name))
            }
        }
        File(folder, "parity/report.txt").writeText(report.toString())
        println(report)
    }
}
