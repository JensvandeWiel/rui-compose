package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.narrowWindow
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public class Breadcrumb(
    public val label: String,
    public val onClick: () -> Unit = {},
)

/**
 * The way to the current page, which comes last and is no link. In a narrow window only that one shows.
 */
@Composable
public fun Breadcrumbs(
    items: List<Breadcrumb>,
    modifier: Modifier = Modifier,
    label: String = "Breadcrumb",
) {
    val narrow = narrowWindow()
    val shown = if (narrow) items.takeLast(1) else items
    FlowRow(
        modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
    ) {
        shown.forEachIndexed { index, item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (index > 0) Separator()
                if (index < shown.lastIndex) LinkCrumb(item) else CurrentCrumb(item.label)
            }
        }
    }
}

@Composable
private fun Separator() {
    Label(
        "/",
        Modifier.semantics { hideFromAccessibility() },
        RuiTheme.typography.sm,
        RuiTheme.colors.mutedForeground,
    )
}

@Composable
private fun LinkCrumb(item: Breadcrumb) {
    val source = remember { MutableInteractionSource() }
    val hovered = source.hovered()
    val colors = RuiTheme.colors
    val style = RuiTheme.typography.sm
    Box(
        Modifier
            .heightIn(min = Metrics.control(ControlSize.Sm))
            .control(source, Radius.sm, onClick = item.onClick),
        contentAlignment = Alignment.Center,
    ) {
        Label(
            item.label,
            style = if (hovered) style.copy(textDecoration = TextDecoration.Underline) else style,
            color = fade(if (hovered) colors.foreground else colors.mutedForeground),
        )
    }
}

@Composable
private fun CurrentCrumb(label: String) {
    Box(Modifier.heightIn(min = Metrics.control(ControlSize.Sm)), contentAlignment = Alignment.Center) {
        Label(label, style = RuiTheme.typography.sm, color = RuiTheme.colors.foreground, weight = FontWeight.Medium)
    }
}
