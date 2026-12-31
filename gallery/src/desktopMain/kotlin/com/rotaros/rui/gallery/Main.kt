package com.rotaros.rui.gallery

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.rotaros.rui.window.RuiWindow

fun main(args: Array<String>) =
    application {
        val state = rememberWindowState(size = DpSize(1200.dp, 840.dp))
        RuiWindow(::exitApplication, "rui gallery", state) { Gallery(args.firstOrNull() ?: "Button") }
    }
