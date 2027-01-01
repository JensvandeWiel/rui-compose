package com.rotaros.rui.gallery.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.Badge
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonGroup
import com.rotaros.rui.components.ButtonRadius
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.Card
import com.rotaros.rui.components.CardVariant
import com.rotaros.rui.components.Chip
import com.rotaros.rui.components.CodeBlock
import com.rotaros.rui.components.Heading
import com.rotaros.rui.components.HeadingScale
import com.rotaros.rui.components.IconButton
import com.rotaros.rui.components.Link
import com.rotaros.rui.components.LinkVariant
import com.rotaros.rui.components.Loading
import com.rotaros.rui.components.LoadingVariant
import com.rotaros.rui.components.ScrollArea
import com.rotaros.rui.components.Separator
import com.rotaros.rui.components.Text
import com.rotaros.rui.components.TextList
import com.rotaros.rui.components.TextVariant
import com.rotaros.rui.components.Tone
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.quoted
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.ScrollbarVisibility
import com.rotaros.rui.theme.rem

private val variant = Control.Choice("variant", ButtonVariant.entries, ButtonVariant.Primary)
private val size = Control.Choice("size", ControlSize.entries, ControlSize.Md)
private val radius = Control.Choice("radius", ButtonRadius.entries, ButtonRadius.Pill)
private val enabled = Control.Flag("enabled", true)
private val loading = Control.Flag("loading")
private val label = Control.Words("text", "Save")

private val button =
    Page(
        "Button",
        "Actions",
        listOf(label, variant, size, radius, enabled, loading),
        code = {
            call(
                "Button",
                "text = ${quoted(it[label])}",
                "onClick = {}",
                it.argument(variant),
                it.argument(size),
                it.argument(radius),
                it.argument(enabled),
                it.argument(loading),
            )
        },
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(rem(0.75f))) {
            Button(
                it[label],
                {
                },
                variant = it[variant],
                size = it[size],
                radius = it[radius],
                enabled = it[enabled],
                loading = it[loading],
            )
            IconButton(RuiIcons.Search, "Search", {}, size = it[size], enabled = it[enabled])
        }
    }

private val group =
    Page(
        "ButtonGroup",
        "Actions",
        listOf(variant, size),
        code = {
            "ButtonGroup(\"Zoom\", variant = ButtonVariant.${it[variant]}, size = ControlSize.${it[size]}) {\n" +
                "    Button(\"In\", {})\n    Button(\"Out\", {})\n}"
        },
    ) {
        ButtonGroup("Zoom", variant = it[variant], size = it[size]) {
            Button("In", {})
            Button("Out", {})
            Button("Reset", {})
        }
    }

private val linkVariant = Control.Choice("variant", LinkVariant.entries, LinkVariant.Default)

private val link =
    Page(
        "Link",
        "Actions",
        listOf(linkVariant),
        code = { call("Link", "\"Documentation\"", "url = \"https://example.com\"", it.argument(linkVariant)) },
    ) { Link("Documentation", "https://example.com", variant = it[linkVariant]) }

private val textVariant = Control.Choice("variant", TextVariant.entries, TextVariant.Body)
private val textTone = Control.Choice("tone", Tone.entries, Tone.Neutral)

private val text =
    Page(
        "Text",
        "Content",
        listOf(textVariant, textTone),
        code = {
            call("Text", "\"A sentence about something.\"", it.argument(textVariant), it.argument(textTone))
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            Text("A sentence about something.", variant = it[textVariant], tone = it[textTone])
            TextList(listOf("First", "Second"), ordered = true)
        }
    }

private val headingScale = Control.Choice("scale", HeadingScale.entries, HeadingScale.Lg)

private val heading =
    Page(
        "Heading",
        "Content",
        listOf(headingScale),
        code = { call("Heading", "\"Planning\"", it.argument(headingScale), "subtitle = \"This week\"") },
    ) { Heading("Planning", scale = it[headingScale], subtitle = "This week") }

private val cardVariant = Control.Choice("variant", CardVariant.entries, CardVariant.Default)

private val card =
    Page(
        "Card",
        "Content",
        listOf(cardVariant),
        code = {
            "Card(${it.argument(cardVariant).orEmpty()}) {\n    Heading(\"A card\", scale = HeadingScale.Md)\n}"
        },
    ) {
        Card(variant = it[cardVariant]) {
            Heading("A card", scale = HeadingScale.Md)
            Text("With something in it.", variant = TextVariant.Muted)
        }
    }

private val tone = Control.Choice("tone", Tone.entries, Tone.Neutral)

private val badge =
    Page(
        "Badge and Chip",
        "Content",
        listOf(tone),
        code = { call("Badge", "\"12\"", it.argument(tone)) + "\nChip(\"Amsterdam\", onRemove = {})" },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(rem(0.75f))) {
            Badge("12", tone = it[tone])
            Chip("Amsterdam", onRemove = {})
        }
    }

private val separator =
    Page("Separator", "Content", code = { "Separator()" }) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(0.75f))) {
            Text("Above")
            Separator()
            Text("Below")
        }
    }

private val loadingVariant = Control.Choice("variant", LoadingVariant.entries, LoadingVariant.Cursor)

private val loadingPage =
    Page(
        "Loading",
        "Feedback",
        listOf(loadingVariant, size),
        code = { call("Loading", it.argument(loadingVariant)?.let { a -> a }, it.argument(size)) },
    ) { Loading(variant = it[loadingVariant], size = it[size]) }

private val lineNumbers = Control.Flag("lineNumbers")

private val code =
    Page(
        "CodeBlock",
        "Content",
        listOf(lineNumbers),
        code = {
            call(
                "CodeBlock",
                "code = \"val answer = 42\"",
                "label = \"Main.kt\"",
                "language = \"kotlin\"",
                it.argument(lineNumbers),
            )
        },
    ) {
        CodeBlock(
            "// The answer\nfun main() {\n    val answer = 42\n    println(\"Answer: \" + answer)\n}",
            "Main.kt",
            language = "kotlin",
            lineNumbers = it[lineNumbers],
        )
    }

private val scrollbar = Control.Choice("scrollbar", ScrollbarVisibility.entries, ScrollbarVisibility.Auto)

private val lazy = Control.Flag("lazy")

private val scroll =
    Page(
        "ScrollArea",
        "Content",
        listOf(scrollbar, lazy),
        code = {
            val visibility = it.argument(scrollbar)?.let { argument -> ", $argument" }.orEmpty()
            if (it[lazy]) {
                "val state = rememberLazyListState()\n\n" +
                    "ScrollArea(state, Modifier.height(rem(10f)), label = \"Log\"$visibility) {\n" +
                    "    LazyColumn(state = state) {\n        items(10_000) { Text(\"Line \${it + 1}\") }\n    }\n}"
            } else {
                "ScrollArea(Modifier.height(rem(10f)), label = \"Log\"$visibility) {\n    Text(\"A long text\")\n}"
            }
        },
    ) {
        val area = Modifier.height(rem(10f)).fillMaxWidth()
        if (it[lazy]) {
            val state = rememberLazyListState()
            ScrollArea(state, area, label = "Log", scrollbar = it[scrollbar]) {
                LazyColumn(state = state) { items(10_000) { line -> Text("Line ${line + 1}") } }
            }
        } else {
            ScrollArea(area, label = "Log", scrollbar = it[scrollbar]) {
                Column { repeat(30) { line -> Text("Line ${line + 1}") } }
            }
        }
    }

val basicPages = listOf(button, group, link, text, heading, card, badge, separator, code, scroll, loadingPage)
