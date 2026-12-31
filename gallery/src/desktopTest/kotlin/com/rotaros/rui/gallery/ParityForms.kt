package com.rotaros.rui.gallery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rotaros.rui.components.Badge
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonGroup
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.Checkbox
import com.rotaros.rui.components.CheckboxGroup
import com.rotaros.rui.components.Chip
import com.rotaros.rui.components.Combobox
import com.rotaros.rui.components.Input
import com.rotaros.rui.components.Menu
import com.rotaros.rui.components.NumberInput
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.RadioGroup
import com.rotaros.rui.components.SegmentedControl
import com.rotaros.rui.components.Select
import com.rotaros.rui.components.Switch
import com.rotaros.rui.components.Textarea
import com.rotaros.rui.components.ToggleGroup

/** A story with `layout: 'centered'`. */
internal fun centered(
    name: String,
    content: @Composable () -> Unit,
) = Scene(name) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

/** A story with the default padding of Storybook. */
internal fun padded(
    name: String,
    content: @Composable () -> Unit,
) = Scene(name) {
    Box(Modifier.fillMaxWidth().padding(16.dp)) { content() }
}

fun formScenes(): List<Scene> =
    listOf(
        centered("Button") { Button("Button", {}) },
        centered("ButtonGroup") {
            ButtonGroup("Periode", variant = ButtonVariant.Outline) {
                Button("Vorige", {})
                Button("Vandaag", {})
                Button("Volgende", {})
            }
        },
        centered("SegmentedControl") {
            val options =
                listOf(
                    Option("day", "Dag"),
                    Option("week", "Week"),
                    Option("month", "Maand"),
                    Option("year", "Jaar", enabled = false),
                )
            SegmentedControl(options, "month", {}, "Periode")
        },
        padded("ToggleGroup") {
            val days = listOf("Ma", "Di", "Wo", "Do", "Vr", "Za", "Zo")
            ToggleGroup(
                days.map { Option(it, it, enabled = it != "Wo") },
                setOf("Wo", "Do", "Vr", "Za"),
                {},
                "Geldt ook op",
            )
        },
        centered("Checkbox") { Checkbox(false, {}, "Stuur me updates", hint = "Hooguit eens per maand.") },
        centered("Switch") { Switch(true, {}, "Meldingen", hint = "Per e-mail, hooguit dagelijks.") },
        centered("RadioGroup") {
            val options =
                listOf(
                    Option("standaard", "Standaard", hint = "Binnen twee dagen."),
                    Option("spoed", "Spoed"),
                    Option("afhalen", "Afhalen", enabled = false),
                )
            RadioGroup(options, "standaard", {}, "Verzending", hint = "Op werkdagen.")
        },
        centered("CheckboxGroup") {
            val options =
                listOf(
                    Option("mail", "E-mail", hint = "Hooguit dagelijks."),
                    Option("sms", "Sms"),
                    Option("push", "Pushbericht", enabled = false),
                )
            CheckboxGroup(options, setOf("mail"), {}, "Meldingen via", hint = "Kies er zoveel als u wilt.")
        },
        centered(
            "Input",
        ) { Input("jan@bedrijf.nl", {}, "E-mail", Modifier.width(320.dp), hint = "We delen dit met niemand.") },
        centered("Textarea") { Textarea("Hallo\nwereld", {}, "Bericht", Modifier.width(320.dp)) },
        centered("NumberInput") {
            NumberInput(10.0, {}, "Aantal", Modifier.width(224.dp), hint = "Van 1 tot 10.", min = 1.0, max = 10.0)
        },
        centered("Select") {
            Select(
                listOf(Option("nl", "Nederland")),
                "nl",
                {},
                "Land",
                Modifier.width(288.dp),
                hint = "Waar we naartoe sturen.",
            )
        },
        centered("Combobox") {
            Combobox(listOf(Option("nl", "Nederland")), null, {
            }, "Land", Modifier.width(288.dp), placeholder = "Typ om te zoeken", hint = "Waar we naartoe sturen.")
        },
        centered("Badge") { Badge("3") },
        centered("Chip") { Chip("Nachtdienst", onRemove = {}) },
        centered("Menu") { Menu(trigger = { Button("Rooster", it::toggle, variant = ButtonVariant.Outline) }) {} },
    )
