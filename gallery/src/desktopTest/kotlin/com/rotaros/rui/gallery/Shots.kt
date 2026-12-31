package com.rotaros.rui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogState
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.Dialog
import com.rotaros.rui.components.DialogWindows
import com.rotaros.rui.components.Drawer
import com.rotaros.rui.components.LocalDialogWindows
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.Select
import com.rotaros.rui.components.Text
import com.rotaros.rui.components.Toaster
import com.rotaros.rui.components.ToasterState
import com.rotaros.rui.components.Tone
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.darkColors
import com.rotaros.rui.theme.lightColors

private const val WIDTH = 640
private const val HEIGHT = 560

@Composable
private fun Stage(
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    RuiTheme(colors = if (dark) darkColors() else lightColors(), reducedMotion = true) {
        Box(Modifier.fillMaxSize().background(RuiTheme.colors.background)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) { content() }
        }
    }
}

/** The inside of a dialog window, drawn where a window cannot open. */
private object InPlace : DialogWindows {
    @Composable
    override fun Window(
        title: String,
        state: DialogState,
        onClose: () -> Unit,
        onKey: (KeyEvent) -> Boolean,
        content: @Composable () -> Unit,
    ) {
        content()
    }
}

private fun open(
    name: String,
    dark: Boolean,
    content: @Composable () -> Unit,
) = Shot("$name-${if (dark) "dark" else "light"}", WIDTH, HEIGHT) { Stage(dark, content) }

/** Every page of the gallery, what only shows once opened, and the whole app wide and narrow. */
fun shots(): List<Shot> =
    listOf(false, true).flatMap { dark ->
        pages.map { page -> open(page.name.replace(' ', '-'), dark) { page.preview(Settings()) } } +
            open("open-dialog", dark) {
                Dialog(true, {}, "Edit profile", description = "Change how others see you.", actions = {
                    Button("Save", {})
                }) { Text("The form goes here.") }
            } +
            open("dialog-window", dark) {
                CompositionLocalProvider(LocalDialogWindows provides InPlace) {
                    Dialog(true, {}, "Edit profile", description = "Change how others see you.", actions = {
                        Button("Save", {})
                    }) { Text("The form goes here.") }
                }
            } +
            open("in-scrolling-page", dark) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PageView(pages.first { it.name == "CodeBlock" })
                }
            } +
            open("open-drawer", dark) { Drawer(true, {}, "Details") { Text("Beside the page.") } } +
            open("open-toast", dark) {
                val toaster = ToasterState()
                toaster.show("Saved", "Your changes are stored.", Tone.Success)
                toaster.show("Could not send", "Try again.", Tone.Error)
                Toaster(toaster)
            } +
            listOf("Menu", "Popover").map { name ->
                Shot("open-$name-${if (dark) "dark" else "light"}", WIDTH, HEIGHT, listOf(Offset(70f, 46f))) {
                    Stage(dark) { pages.first { it.name == name }.preview(Settings()) }
                }
            } +
            Shot("open-select-${if (dark) "dark" else "light"}", WIDTH, HEIGHT, listOf(Offset(80f, 72f))) {
                Stage(dark) {
                    val options = listOf(Option("a", "Amsterdam"), Option("r", "Rotterdam"), Option("u", "Utrecht"))
                    Select(options, "r", {}, "City")
                }
            }
    } +
        listOf(
            Shot("app-wide", 1200, 840) { Gallery() },
            Shot("app-narrow", 400, 800) { Gallery() },
        )
