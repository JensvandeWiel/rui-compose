package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.AlertDialog
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.Combobox
import com.rotaros.rui.components.Dialog
import com.rotaros.rui.components.Drawer
import com.rotaros.rui.components.DrawerSide
import com.rotaros.rui.components.LocalToaster
import com.rotaros.rui.components.Menu
import com.rotaros.rui.components.MultiCombobox
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.Popover
import com.rotaros.rui.components.Select
import com.rotaros.rui.components.Text
import com.rotaros.rui.components.Tone
import com.rotaros.rui.components.Tooltip
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.Stack
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.state
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LATER = 5000L

private val cities = listOf(Option("ams", "Amsterdam"), Option("rtm", "Rotterdam"), Option("utr", "Utrecht"))
private const val CITIES = "val cities = listOf(Option(\"ams\", \"Amsterdam\"), Option(\"rtm\", \"Rotterdam\"))"
private val enabled = Control.Flag("enabled", true)
private val tone = Control.Choice("tone", Tone.entries, Tone.Success)
private val side = Control.Choice("side", DrawerSide.entries, DrawerSide.End)

private val select =
    Page(
        "Select",
        "Forms",
        listOf(enabled),
        code = {
            "$CITIES\n${state("city", "null as String?")}\n\n" +
                call(
                    "Select",
                    "cities",
                    "city",
                    "{ city = it }",
                    "label = \"City\"",
                    "placeholder = \"Choose\"",
                    it.argument(enabled),
                )
        },
    ) {
        var city by remember { mutableStateOf<String?>(null) }
        Select(cities, city, { value -> city = value }, "City", placeholder = "Choose", enabled = it[enabled])
    }

private val combobox =
    Page(
        "Combobox",
        "Forms",
        listOf(enabled),
        code = {
            "$CITIES\n${state("city", "null as String?")}\n\n" +
                call("Combobox", "cities", "city", "{ city = it }", "label = \"City\"", it.argument(enabled))
        },
    ) {
        var city by remember { mutableStateOf<String?>("ams") }
        var many by remember { mutableStateOf(setOf("rtm")) }
        Stack {
            Combobox(cities, city, { value -> city = value }, "City", enabled = it[enabled])
            MultiCombobox(cities, many, { value -> many = value }, "Cities", enabled = it[enabled])
        }
    }

private val popover =
    Page(
        "Popover",
        "Overlays",
        code = { "Popover(trigger = { Button(\"Details\", it::toggle) }) {\n    Text(\"More about this.\")\n}" },
    ) {
        Popover(
            trigger = { Button("Details", it::toggle, variant = ButtonVariant.Outline) },
        ) { Text("More about this.") }
    }

private val tooltip =
    Page(
        "Tooltip",
        "Overlays",
        code = { "Tooltip(\"Saves your work\") {\n    Button(\"Save\", {})\n}" },
    ) { Tooltip("Saves your work") { Button("Save", {}) } }

private val menu =
    Page(
        "Menu",
        "Overlays",
        code = {
            "Menu(trigger = { Button(\"Actions\", it::toggle) }) {\n    MenuItem(\"Rename\", {})\n" +
                "    MenuSeparator()\n    MenuItem(\"Delete\", {}, tone = Tone.Error)\n}"
        },
    ) {
        var hidden by remember { mutableStateOf(false) }
        Menu(trigger = { Button("Actions", it::toggle, variant = ButtonVariant.Outline) }) {
            MenuItem("Rename", {})
            MenuCheckboxItem("Show hidden", hidden, { value -> hidden = value })
            MenuSeparator()
            MenuItem("Delete", {}, tone = Tone.Error)
        }
    }

private val wide = Control.Flag("wide")

private val dialog =
    Page(
        "Dialog",
        "Overlays",
        listOf(wide),
        code = {
            state("open", "false") + "\n\nButton(\"Edit\", { open = true })\n" +
                call(
                    "Dialog",
                    "open",
                    "{ open = false }",
                    "title = \"Edit profile\"",
                    "maxWidth = rem(47.5f)".takeIf { _ -> it[wide] },
                )
        },
    ) {
        var open by remember { mutableStateOf(false) }
        Button("Edit", { open = true })
        Dialog(
            open,
            { open = false },
            "Edit profile",
            description = "Change how others see you.",
            actions = {
                Button("Cancel", { open = false }, variant = ButtonVariant.Outline)
                Button("Save", { open = false })
            },
            maxWidth = rem(if (it[wide]) 47.5f else 32f),
        )
    }

private val alertDialog =
    Page(
        "AlertDialog",
        "Overlays",
        code = {
            state("open", "false") + "\n\nButton(\"Delete\", { open = true })\n" +
                call(
                    "AlertDialog",
                    "open",
                    "\"Delete project?\"",
                    "\"This cannot be undone.\"",
                    "\"Delete\"",
                    "onConfirm = { open = false }",
                    "onCancel = { open = false }",
                    "danger = true",
                )
        },
    ) {
        var open by remember { mutableStateOf(false) }
        Button("Delete", { open = true }, variant = ButtonVariant.Danger)
        AlertDialog(open, "Delete project?", "This cannot be undone.", "Delete", {
            open = false
        }, { open = false }, danger = true)
    }

private val drawer =
    Page(
        "Drawer",
        "Overlays",
        listOf(side),
        code = {
            state("open", "false") + "\n\nButton(\"Open\", { open = true })\n" +
                call("Drawer", "open", "{ open = false }", "title = \"Details\"", it.argument(side)) +
                " {\n    Text(\"Beside the page.\")\n}"
        },
    ) {
        var open by remember { mutableStateOf(false) }
        Button("Open", { open = true })
        Drawer(open, { open = false }, "Details", side = it[side]) { Text("Beside the page.") }
    }

private val toast =
    Page(
        "Toast",
        "Overlays",
        listOf(tone),
        code = {
            "// Once, at the root: Toaster(LocalToaster.current)\nval toaster = LocalToaster.current\n" +
                "Button(\"Save\", { toaster.show(\"Saved\", tone = Tone.${it[tone]}) })"
        },
    ) {
        val toaster = LocalToaster.current
        val scope = rememberCoroutineScope()
        Stack {
            Button("Save", { toaster.show("Saved", "Your changes are stored.", tone = it[tone]) })
            // Time to minimize the window and see the desktop notification.
            Button(
                "Save in 5 seconds",
                {
                    scope.launch {
                        delay(LATER)
                        toaster.show("Saved", "Your changes are stored.", tone = it[tone])
                    }
                },
                variant = ButtonVariant.Outline,
            )
        }
    }

val selectPages = listOf(select, combobox)
val overlayPages = listOf(popover, tooltip, menu, dialog, alertDialog, drawer, toast)
