package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.Checkbox
import com.rotaros.rui.components.FieldVariant
import com.rotaros.rui.components.Input
import com.rotaros.rui.components.InputGroup
import com.rotaros.rui.components.InputGroupText
import com.rotaros.rui.components.NumberInput
import com.rotaros.rui.components.OtpInput
import com.rotaros.rui.components.Slider
import com.rotaros.rui.components.Switch
import com.rotaros.rui.components.Textarea
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.Settings
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.state

private val variant = Control.Choice("variant", FieldVariant.entries, FieldVariant.Default)
internal val fieldEnabled = Control.Flag("enabled", true)
internal val failed = Control.Flag("error")

internal fun Settings.error() = "error = \"This is not right\"".takeIf { this[failed] }

internal fun Settings.message() = "This is not right".takeIf { this[failed] }

private fun field(
    name: String,
    initial: String,
    vararg arguments: String?,
): String = state("value", initial) + "\n\n" + call(name, "value = value", "onValueChange = { value = it }", *arguments)

private val input =
    Page(
        "Input",
        "Forms",
        listOf(variant, fieldEnabled, failed),
        code = {
            field(
                "Input",
                "\"\"",
                "label = \"Name\"",
                it.argument(variant),
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf("") }
        Input(value, {
            value = it
        }, "Name", variant = it[variant], enabled = it[fieldEnabled], error = it.message(), placeholder = "Ada")
    }

private val resizable = Control.Flag("resizable", true)

private val textarea =
    Page(
        "Textarea",
        "Forms",
        listOf(variant, resizable, fieldEnabled, failed),
        code = {
            field(
                "Textarea",
                "\"\"",
                "label = \"Notes\"",
                "minLines = 3",
                "maxLines = 8",
                it.argument(variant),
                it.argument(resizable),
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf("") }
        Textarea(
            value,
            { value = it },
            "Notes",
            variant = it[variant],
            maxLines = 8,
            resizable = it[resizable],
            enabled = it[fieldEnabled],
            error = it.message(),
        )
    }

private val number =
    Page(
        "NumberInput",
        "Forms",
        listOf(fieldEnabled, failed),
        code = {
            field(
                "NumberInput",
                "null as Double?",
                "label = \"Hours\"",
                "min = 0.0",
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf<Double?>(8.0) }
        NumberInput(value, { value = it }, "Hours", min = 0.0, enabled = it[fieldEnabled], error = it.message())
    }

private val slider =
    Page(
        "Slider",
        "Forms",
        listOf(fieldEnabled, failed),
        code = {
            field(
                "Slider",
                "1.0",
                "label = \"XP multiplier\"",
                "min = 0.0",
                "max = 10.0",
                "step = 0.5",
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf(1.0) }
        Slider(
            value,
            { value = it },
            "XP multiplier",
            min = 0.0,
            max = 10.0,
            step = 0.5,
            enabled = it[fieldEnabled],
            error = it.message(),
        )
    }

private val otp =
    Page(
        "OtpInput",
        "Forms",
        listOf(fieldEnabled, failed),
        code = {
            field(
                "OtpInput",
                "\"\"",
                "label = \"Code\"",
                "groupSize = 3",
                it.argument(fieldEnabled),
                it.error(),
            )
        },
    ) {
        var value by remember { mutableStateOf("12") }
        OtpInput(value, { value = it }, "Code", enabled = it[fieldEnabled], error = it.message(), groupSize = 3)
    }

private val inputGroup =
    Page(
        "InputGroup",
        "Forms",
        code = {
            state("value", "\"\"") +
                "\n\nInputGroup(\"Website\") {\n    InputGroupText(\"https://\")\n" +
                "    Input(value, { value = it }, \"Website\")\n}"
        },
    ) {
        var value by remember { mutableStateOf("") }
        InputGroup("Website") {
            InputGroupText("https://")
            Input(value, { value = it }, "Website")
        }
    }

private val checkbox =
    Page(
        "Checkbox",
        "Forms",
        listOf(fieldEnabled, failed),
        code = {
            state("checked", "false") + "\n\n" +
                call(
                    "Checkbox",
                    "checked = checked",
                    "onCheckedChange = { checked = it }",
                    "label = \"Send mail\"",
                    it.argument(fieldEnabled),
                    it.error(),
                )
        },
    ) {
        var checked by remember { mutableStateOf(true) }
        Checkbox(checked, { value -> checked = value }, "Send mail", enabled = it[fieldEnabled], error = it.message())
    }

private val switch =
    Page(
        "Switch",
        "Forms",
        listOf(fieldEnabled),
        code = {
            state("checked", "false") + "\n\n" +
                call(
                    "Switch",
                    "checked = checked",
                    "onCheckedChange = { checked = it }",
                    "label = \"Notifications\"",
                    it.argument(fieldEnabled),
                )
        },
    ) {
        var checked by remember { mutableStateOf(true) }
        Switch(checked, { value -> checked = value }, "Notifications", enabled = it[fieldEnabled])
    }

val formPages =
    listOf(input, textarea, number, slider, otp, inputGroup, checkbox, switch) + choicePages
