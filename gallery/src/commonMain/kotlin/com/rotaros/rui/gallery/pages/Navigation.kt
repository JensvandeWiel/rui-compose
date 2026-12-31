package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.Accordion
import com.rotaros.rui.components.AccordionSection
import com.rotaros.rui.components.AccordionVariant
import com.rotaros.rui.components.Breadcrumb
import com.rotaros.rui.components.Breadcrumbs
import com.rotaros.rui.components.NavPill
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.Orientation
import com.rotaros.rui.components.Step
import com.rotaros.rui.components.Stepper
import com.rotaros.rui.components.Tabs
import com.rotaros.rui.components.TabsVariant
import com.rotaros.rui.components.Text
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.state
import com.rotaros.rui.theme.rem

private val stepper =
    Page(
        "Stepper",
        "Navigation",
        code = {
            "Stepper(listOf(Step(\"Details\"), Step(\"Payment\"), Step(\"Done\")), current = 1, label = \"Order\")"
        },
    ) { Stepper(listOf(Step("Details"), Step("Payment", "By card"), Step("Done")), 1, "Order") }

private val pages = listOf(Option("plan", "Planning"), Option("team", "Team"), Option("reports", "Reports"))
private const val PAGES = "val pages = listOf(Option(\"plan\", \"Planning\"), Option(\"team\", \"Team\"))"

private val tabsOrientation = Control.Choice("orientation", Orientation.entries, Orientation.Horizontal)
private val tabsVariant = Control.Choice("variant", TabsVariant.entries, TabsVariant.Line)

private val tabs =
    Page(
        "Tabs",
        "Navigation",
        listOf(tabsOrientation, tabsVariant),
        code = {
            val call =
                call(
                    "Tabs",
                    "pages",
                    "page",
                    "{ page = it }",
                    it.argument(tabsOrientation),
                    it.argument(tabsVariant),
                )
            "$PAGES\n${state("page", "\"plan\"")}\n\n$call {\n    Text(it)\n}"
        },
    ) {
        var page by remember { mutableStateOf("plan") }
        Tabs(pages, page, { page = it }, orientation = it[tabsOrientation], variant = it[tabsVariant]) {
            Text("Panel of $it")
        }
    }

private val navPill =
    Page(
        "NavPill",
        "Navigation",
        code = { "$PAGES\n${state("page", "\"plan\"")}\n\nNavPill(pages, page, { page = it }, label = \"Sections\")" },
    ) {
        var page by remember { mutableStateOf("plan") }
        NavPill(pages, page, { page = it }, "Sections")
    }

private val accordionVariant = Control.Choice("variant", AccordionVariant.entries, AccordionVariant.Framed)

private val accordion =
    Page(
        "Accordion",
        "Navigation",
        listOf(accordionVariant),
        code = {
            val variant = it.argument(accordionVariant)?.let { argument -> "    $argument,\n" }.orEmpty()
            state("open", "setOf<String>()") +
                "\n\nAccordion(\n    listOf(AccordionSection(\"a\", \"Shipping\") { Text(\"Two days.\") }),\n" +
                "    open,\n    { open = it },\n$variant)"
        },
    ) {
        var open by remember { mutableStateOf(setOf("a")) }
        Accordion(
            listOf(
                AccordionSection("a", "Shipping") { Text("Two days.") },
                AccordionSection("b", "Returns") { Text("Within a month.") },
            ),
            open,
            { open = it },
            variant = it[accordionVariant],
        )
    }

private val breadcrumbs =
    Page(
        "Breadcrumbs",
        "Navigation",
        code = { "Breadcrumbs(listOf(Breadcrumb(\"Projects\"), Breadcrumb(\"Rui\")))" },
    ) { Breadcrumbs(listOf(Breadcrumb("Projects"), Breadcrumb("Rui"), Breadcrumb("Settings"))) }

val navigationPages =
    listOf(stepper, tabs, navPill, accordion, breadcrumbs)
