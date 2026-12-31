package com.rotaros.rui.gallery

import com.rotaros.rui.components.AppShell
import com.rotaros.rui.components.Avatar
import com.rotaros.rui.components.Badge
import com.rotaros.rui.components.Breadcrumb
import com.rotaros.rui.components.Breadcrumbs
import com.rotaros.rui.components.FieldVariant
import com.rotaros.rui.components.IconButton
import com.rotaros.rui.components.Input
import com.rotaros.rui.components.SidebarGroup
import com.rotaros.rui.components.SidebarItem
import com.rotaros.rui.components.SidebarSubItem
import com.rotaros.rui.components.SidebarToggle
import com.rotaros.rui.components.SidebarUser
import com.rotaros.rui.components.Text
import com.rotaros.rui.components.Wordmark
import com.rotaros.rui.components.rememberSidebarState
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize

private fun shell(
    name: String,
    width: Int,
    height: Int,
    collapsed: Boolean,
) = Scene(name, width, height) {
    AppShell(
        state = rememberSidebarState(collapsed),
        header = { Wordmark("rotaros", product = "rooster") },
        collapsedHeader = { Wordmark("rotaros", short = true) },
        sidebar = {
            SidebarGroup("Werkruimte") {
                SidebarItem("Inzicht", RuiIcons.ChartColumn, current = true)
                SidebarItem("Medewerkers", RuiIcons.Users, subItems = { SidebarSubItem("Team", {}) })
                SidebarItem("Taken", RuiIcons.Zap, end = { Badge("3") })
                SidebarItem("Beveiliging", RuiIcons.ShieldCheck, enabled = false)
            }
        },
        footer = {
            SidebarGroup {
                SidebarItem("Help", RuiIcons.CircleQuestionMark)
                SidebarItem("Docs", RuiIcons.BookOpen)
                SidebarToggle()
            }
            SidebarUser("Jan de Wit", "jan@bedrijf.nl", menu = {})
        },
        topbarStart = { Breadcrumbs(listOf(Breadcrumb("Rotaros Solutions", {}), Breadcrumb("Inzicht"))) },
        topbarCenter = {
            Input(
                "",
                {},
                "Zoeken",
                variant = FieldVariant.Ghost,
                size = ControlSize.Sm,
                hideLabel = true,
                placeholder = "Zoek in rooster",
                start = { Icon(RuiIcons.Search) },
            )
        },
        topbarEnd = {
            IconButton(RuiIcons.Bell, "Meldingen", {}, size = ControlSize.Sm)
            Avatar("Jan de Wit", decorative = true)
        },
    ) {
        Text("Hier komt de pagina.")
    }
}

fun shellScenes(): List<Scene> =
    listOf(
        shell("AppShell-default", 1200, 840, collapsed = false),
        shell("AppShell-collapsed", 1200, 840, collapsed = true),
        shell("AppShell-narrow", 400, 800, collapsed = false),
    )
