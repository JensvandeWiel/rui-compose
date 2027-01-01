package com.rotaros.rui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.toSize
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.rememberRoving
import com.rotaros.rui.foundation.rovingItem
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** `Ghost` has no line: the tabs look like the items of a `Sidebar`. */
public enum class TabsVariant { Line, Ghost }

/**
 * The tabs, in a row or with `Vertical` in a column. A line, or with `Ghost` a tint and a short bar, slides to the
 * chosen one; the arrow keys move between them. A column puts each [Option.group] under its heading, and
 * with `Sm` fits more tabs in a low window.
 */
@Composable
public fun <T> TabList(
    tabs: List<Option<T>>,
    value: T,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    variant: TabsVariant = TabsVariant.Line,
    size: ControlSize = ControlSize.Md,
) {
    val selected = tabs.indexOfFirst { it.value == value }
    val vertical = orientation == Orientation.Vertical
    val roving =
        rememberRoving(
            count = tabs.size,
            tabStop = selected,
            enabled = { tabs[it].enabled },
            onMove = { onValueChange(tabs[it].value) },
        )
    val places = remember { mutableStateMapOf<Int, TabPlace>() }
    val indicator = Modifier.tabIndicator(selected, places[selected], vertical, variant)
    val item: @Composable (Int, Modifier) -> Unit = { index, fill ->
        TabItem(
            tabs[index],
            index == selected,
            variant,
            size,
            fill
                .onGloballyPositioned {
                    places[index] = TabPlace(it.positionInParent(), it.size.toSize())
                }.rovingItem(roving, index, horizontal = !vertical, vertical = vertical),
        ) { onValueChange(tabs[index].value) }
    }
    if (vertical) {
        Column(
            modifier
                .width(IntrinsicSize.Max)
                .widthIn(min = rem(12f))
                .selectableGroup()
                .then(indicator),
            verticalArrangement = Arrangement.spacedBy(rem(0.25f)),
        ) {
            tabs.forEachIndexed { index, tab ->
                val heading = tab.group
                if (heading != null && tabs.getOrNull(index - 1)?.group != heading) {
                    val space = if (index == 0) rem(0f) else rem(0.75f)
                    GroupLabel(heading, Modifier.padding(top = space), inset = rem(TAB_INSET))
                }
                item(index, Modifier.fillMaxWidth())
            }
        }
    } else {
        Row(
            modifier.horizontalScroll(rememberScrollState()).selectableGroup().then(indicator),
            horizontalArrangement = Arrangement.spacedBy(rem(0.25f)),
        ) {
            for (index in tabs.indices) item(index, Modifier)
        }
    }
}

@Composable
private fun <T> TabItem(
    tab: Option<T>,
    on: Boolean,
    variant: TabsVariant,
    size: ControlSize,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val source = choiceSource()
    val colors = RuiTheme.colors
    val hovered = source.hovered(tab.enabled)
    val color = if (on || hovered) colors.foreground else colors.mutedForeground
    val ghost = variant == TabsVariant.Ghost
    val shape = if (ghost) Radius.md else Radius.sm
    val tint =
        when {
            !ghost -> Color.Unspecified
            on -> colors.foreground.copy(alpha = RuiColors.TINT_SELECTED)
            hovered -> colors.hoverTint
            else -> colors.hoverTint.copy(alpha = 0f)
        }
    Row(
        modifier
            .dimmed(tab.enabled)
            .heightIn(min = Metrics.control(size))
            .focusRing(source, shape, inset = true)
            .hoverable(source, tab.enabled)
            .pointerHoverIcon(PointerIcon.Hand)
            .selectable(on, source, null, tab.enabled, Role.Tab, onClick)
            .surface(shape, tint)
            .padding(horizontal = rem(TAB_INSET)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tab.icon?.let { Icon(it, tint = color) }
        Label(tab.label, style = RuiTheme.typography.sm, color = color, weight = FontWeight.Medium, maxLines = 1)
    }
}

/**
 * Tabs with their panel; the panels cross-fade. With `Vertical` the tabs stand beside the panel, or above it in a
 * narrow window.
 */
@Composable
public fun <T> Tabs(
    tabs: List<Option<T>>,
    value: T,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    variant: TabsVariant = TabsVariant.Line,
    size: ControlSize = ControlSize.Md,
    panel: @Composable (T) -> Unit,
) {
    val content: @Composable (Modifier) -> Unit = { fill ->
        Crossfade(value, fill, RuiTheme.motion.spec(RuiTheme.motion.crossfade), label = "panel") { panel(it) }
    }
    val narrow = LocalWindowInfo.current.containerSize.width < with(LocalDensity.current) { rem(NARROW).toPx() }
    if (orientation == Orientation.Vertical && !narrow) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(rem(1.5f))) {
            TabList(tabs, value, onValueChange, orientation = orientation, variant = variant, size = size)
            content(Modifier.weight(1f))
        }
    } else {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            TabList(tabs, value, onValueChange, orientation = orientation, variant = variant, size = size)
            content(Modifier)
        }
    }
}

private const val NARROW = 48f
private const val TAB_INSET = 0.875f
