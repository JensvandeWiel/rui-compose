package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

@Composable
internal fun PlainTopBar(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, content = content)
}

/** The top row: the header of the sidebar over the sidebar, and the top bar beside it. */
@Composable
internal fun RowScope.ShellBar(
    slots: ShellSlots,
    sidebar: SidebarContext,
    narrow: Boolean,
    /** The middle stands below, so this row is as low as its controls. */
    compact: Boolean,
    /** The pages are in the bar at the bottom, so there is no menu to open here. */
    tabbed: Boolean,
) {
    // A window's title bar is lower than the header of a page, and keeps its height on a narrow screen.
    val titled = LocalWindowChrome.current != null
    val height =
        when {
            titled -> Modifier.heightIn(min = rem(3f))
            compact -> Modifier.padding(top = rem(0.5f))
            // On a phone the row sits under the status bar already, and holds little.
            else -> Modifier.heightIn(min = rem(if (narrow) 2.25f else 4f))
        }
    if (slots.sidebar != null && !narrow) ShellHeader(slots, sidebar, height)
    Row(
        height
            .weight(1f)
            .padding(start = rem(if (narrow) 0.75f else 0.5f), end = rem(if (narrow) 0.75f else 1f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (slots.sidebar != null && narrow && !tabbed) {
            IconButton(
                RuiIcons.PanelLeft,
                RuiTheme.labels.menu,
                { sidebar.state.open = true },
                size = ControlSize.Sm,
            )
        }
        Row(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            slots.topbarStart?.invoke(this)
        }
        if (slots.topbarCenter != null &&
            !compact
        ) {
            Box(Modifier.widthIn(max = rem(22f))) { slots.topbarCenter.invoke() }
        }
        if (slots.topbarEnd != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                verticalAlignment = Alignment.CenterVertically,
                content = slots.topbarEnd,
            )
        }
    }
}

/** The middle of the top bar on a narrow screen. */
@Composable
internal fun ShellBarBelow(
    content: @Composable () -> Unit,
    titled: Boolean,
) {
    val top = rem(if (titled) 0f else 0.75f)
    Box(
        Modifier.fillMaxWidth().padding(start = rem(0.75f), end = rem(0.75f), top = top, bottom = rem(0.5f)),
        propagateMinConstraints = true,
    ) {
        content()
    }
}

@Composable
private fun ShellHeader(
    slots: ShellSlots,
    sidebar: SidebarContext,
    modifier: Modifier,
) {
    val width by sidebarWidth(sidebar.collapsed)
    Box(modifier.width(width).clipToBounds(), contentAlignment = Alignment.CenterStart) {
        CompositionLocalProvider(
            LocalSidebar provides sidebar,
            LocalWordmarkSize provides if (sidebar.collapsed) 24f else 20f,
        ) {
            if (sidebar.collapsed) {
                Box(Modifier.width(width), contentAlignment = Alignment.Center) { slots.collapsedHeader?.invoke() }
            } else {
                Box(Modifier.padding(start = rem(1.25f), end = rem(0.75f))) { slots.header?.invoke() }
            }
        }
    }
}
