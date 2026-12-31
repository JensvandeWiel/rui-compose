package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.CheckboxGroup
import com.rotaros.rui.components.FileUpload
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.Orientation
import com.rotaros.rui.components.PickedFile
import com.rotaros.rui.components.RadioGroup
import com.rotaros.rui.components.SegmentedControl
import com.rotaros.rui.components.ToggleGroup
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.state

private val choices = listOf(Option("day", "Day"), Option("week", "Week"), Option("month", "Month"))
private const val CHOICES = "val options = listOf(Option(\"day\", \"Day\"), Option(\"week\", \"Week\"))"
private val orientation = Control.Choice("orientation", Orientation.entries, Orientation.Vertical)

private val radio =
    Page(
        "RadioGroup",
        "Forms",
        listOf(orientation, fieldEnabled, failed),
        code = {
            "$CHOICES\n${state("value", "\"week\"")}\n\n" +
                call(
                    "RadioGroup",
                    "options",
                    "value",
                    "{ value = it }",
                    "label = \"View\"",
                    it.argument(orientation),
                    it.argument(fieldEnabled),
                    it.error(),
                )
        },
    ) {
        var value by remember { mutableStateOf("week") }
        RadioGroup(
            choices,
            value,
            { v -> value = v },
            "View",
            orientation = it[orientation],
            enabled = it[fieldEnabled],
            error = it.message(),
        )
    }

private val checkboxes =
    Page(
        "CheckboxGroup",
        "Forms",
        listOf(fieldEnabled),
        code = {
            "$CHOICES\n${state("selected", "setOf(\"week\")")}\n\n" +
                call(
                    "CheckboxGroup",
                    "options",
                    "selected",
                    "{ selected = it }",
                    "label = \"Views\"",
                    "selectAll = \"All\"",
                    it.argument(fieldEnabled),
                )
        },
    ) {
        var selected by remember { mutableStateOf(setOf("week")) }
        CheckboxGroup(
            choices,
            selected,
            { value -> selected = value },
            "Views",
            selectAll = "All",
            enabled = it[fieldEnabled],
        )
    }

private val segmented =
    Page(
        "SegmentedControl",
        "Forms",
        listOf(fieldEnabled),
        code = {
            "$CHOICES\n${state("value", "\"week\"")}\n\n" +
                call(
                    "SegmentedControl",
                    "options",
                    "value",
                    "{ value = it }",
                    "label = \"View\"",
                    it.argument(fieldEnabled),
                )
        },
    ) {
        var value by remember { mutableStateOf("week") }
        SegmentedControl(choices, value, { v -> value = v }, "View", enabled = it[fieldEnabled])
    }

private val toggles =
    Page(
        "ToggleGroup",
        "Forms",
        listOf(fieldEnabled),
        code = {
            "$CHOICES\n${state("selected", "setOf(\"week\")")}\n\n" +
                call(
                    "ToggleGroup",
                    "options",
                    "selected",
                    "{ selected = it }",
                    "label = \"Views\"",
                    it.argument(fieldEnabled),
                )
        },
    ) {
        var selected by remember { mutableStateOf(setOf("week")) }
        ToggleGroup(choices, selected, { value -> selected = value }, "Views", enabled = it[fieldEnabled])
    }

private val upload =
    Page(
        "FileUpload",
        "Forms",
        listOf(fieldEnabled),
        code = {
            state("files", "emptyList<PickedFile>()") + "\n\n" +
                call(
                    "FileUpload",
                    "files",
                    "{ files = it }",
                    "label = \"Attachments\"",
                    "multiple = true",
                    it.argument(fieldEnabled),
                )
        },
    ) {
        var files by remember { mutableStateOf(listOf(PickedFile("report.pdf", 48_000, "report.pdf"))) }
        FileUpload(files, { value -> files = value }, "Attachments", multiple = true, enabled = it[fieldEnabled])
    }

val choicePages =
    listOf(radio, checkboxes, segmented, toggles, upload)
