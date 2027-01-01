package com.rotaros.rui.gallery.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.Alert
import com.rotaros.rui.components.Avatar
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.EmptyState
import com.rotaros.rui.components.Image
import com.rotaros.rui.components.ItemList
import com.rotaros.rui.components.ListItem
import com.rotaros.rui.components.Material
import com.rotaros.rui.components.Message
import com.rotaros.rui.components.ProductCard
import com.rotaros.rui.components.Progress
import com.rotaros.rui.components.Skeleton
import com.rotaros.rui.components.SkeletonGroup
import com.rotaros.rui.components.Sparkline
import com.rotaros.rui.components.StatCard
import com.rotaros.rui.components.Tone
import com.rotaros.rui.components.Trend
import com.rotaros.rui.components.TrendDirection
import com.rotaros.rui.components.UserCard
import com.rotaros.rui.components.Wordmark
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.rem

private val tone = Control.Choice("tone", Tone.entries, Tone.Info)
private val typing = Control.Flag("typing")

private val alert =
    Page(
        "Alert",
        "Feedback",
        listOf(tone),
        code = {
            call(
                "Alert",
                "\"Planning published\"",
                "description = \"Everyone got a message.\"",
                it.argument(tone),
            )
        },
    ) { Alert("Planning published", description = "Everyone got a message.", tone = it[tone]) }

private val message =
    Page("Message", "Feedback", listOf(tone), code = { call("Message", "\"Saved\"", it.argument(tone)) }) {
        Message("Saved", tone = it[tone])
    }

@Suppress("DEPRECATION")
private val empty =
    Page(
        "EmptyState",
        "Feedback",
        code = {
            call(
                "EmptyState",
                "\"No shifts yet\"",
                "description = \"Add one to start.\"",
                "icon = RuiIcons.Calendar",
            )
        },
    ) {
        EmptyState("No shifts yet", description = "Add one to start.", icon = RuiIcons.Calendar) {
            Button("Add shift", {}, icon = RuiIcons.Plus)
        }
    }

private val progress =
    Page(
        "Progress",
        "Feedback",
        listOf(tone),
        code = { call("Progress", "\"Uploading\"", "value = 0.6f", it.argument(tone)) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            Progress("Uploading", value = 0.6f, tone = it[tone])
            Progress("Waiting")
        }
    }

private val skeleton =
    Page(
        "Skeleton",
        "Feedback",
        code = { "SkeletonGroup {\n    Skeleton()\n    Skeleton()\n}" },
    ) {
        SkeletonGroup {
            Skeleton()
            Skeleton(Modifier.width(rem(12f)).height(rem(1f)))
        }
    }

private val avatar =
    Page(
        "Avatar and UserCard",
        "Content",
        code = { "Avatar(\"Ada Lovelace\")\nUserCard(\"Ada Lovelace\", description = \"Planner\")" },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            Avatar("Ada Lovelace")
            UserCard("Ada Lovelace", description = "Planner")
        }
    }

private val items =
    Page(
        "ItemList",
        "Content",
        code = { "ItemList(\"Projects\") {\n    ListItem(\"Rui\", description = \"Design system\", onClick = {})\n}" },
    ) {
        ItemList("Projects") {
            ListItem("Rui", description = "Design system", onClick = {})
            ListItem("Clockin", description = "Time registration", onClick = {}, divider = false)
        }
    }

private val stat =
    Page(
        "StatCard",
        "Content",
        code = {
            "StatCard(\"Hours this week\", \"128\") {\n" +
                "    Trend(\"12% since last week\", TrendDirection.Up, tone = Tone.Success)\n" +
                "    Sparkline(listOf(3.0, 5.0, 4.0, 8.0))\n}"
        },
    ) {
        StatCard("Hours this week", "128") {
            Trend("12% since last week", TrendDirection.Up, tone = Tone.Success)
            Sparkline(listOf(3.0, 5.0, 4.0, 8.0, 7.0, 9.0))
        }
    }

private val image =
    Page(
        "Image",
        "Content",
        code = {
            "Image(painter = null, description = \"Team photo\", modifier = Modifier.size(rem(10f)), loading = true)"
        },
    ) { Image(null, "Team photo", Modifier.size(rem(10f)), failed = true) }

private val material =
    Page(
        "Material",
        "Brand",
        code = { "Material(Modifier.size(rem(12f))) {\n    Text(\"On the frame\")\n}" },
    ) { Material(Modifier.width(rem(20f)).height(rem(10f))) {} }

private val product =
    Page(
        "ProductCard",
        "Brand",
        code = { call("ProductCard", "\"clockin\"", "\"Time registration for teams.\"") },
    ) { ProductCard("clockin", "Time registration for teams.", Modifier.width(rem(20f))) }

private val wordmark =
    Page("Wordmark", "Brand", listOf(typing), code = { call("Wordmark", "\"rotaros\"", it.argument(typing)) }) {
        Wordmark("rotaros", typing = it[typing])
    }

val displayPages =
    listOf(
        alert,
        message,
        empty,
        progress,
        skeleton,
    ) +
        navigationPages +
        listOf(
            avatar,
            items,
            stat,
            image,
        ) +
        listOf(material, product, wordmark)
