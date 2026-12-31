package com.rotaros.rui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiThemeColors
import com.rotaros.rui.theme.mix
import com.rotaros.rui.theme.rem

private const val EXPANDED = 15.5f
private const val COLLAPSED = 4.25f
private const val PAGE_TINT = 0.06f
private const val LIGHT_BORDER = 0.28f
private const val DARK_BORDER = 0.14f

@Composable
internal fun sidebarWidth(collapsed: Boolean) =
    animateDpAsState(
        rem(if (collapsed) COLLAPSED else EXPANDED),
        RuiTheme.motion.spec(),
        label = "sidebar",
    )

/** The items of the sidebar, and what stays at its bottom. */
@Composable
internal fun ShellSidebar(
    slots: ShellSlots,
    sidebar: SidebarContext,
) {
    val width by sidebarWidth(sidebar.collapsed)
    val label = RuiTheme.labels.menu
    Column(
        Modifier
            .width(width)
            .fillMaxHeight()
            .clipToBounds()
            .semantics {
                paneTitle = label
                isTraversalGroup = true
            }.padding(bottom = rem(0.75f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
    ) {
        SidebarLists(slots, sidebar, Modifier.weight(1f))
    }
}

@Composable
private fun SidebarLists(
    slots: ShellSlots,
    sidebar: SidebarContext,
    scrolling: Modifier,
) {
    CompositionLocalProvider(LocalSidebar provides sidebar) {
        ScrollArea(scrolling) {
            MarkedItems(sidebar.collapsed) {
                ItemList(
                    Modifier.padding(horizontal = rem(0.75f)).padding(top = rem(if (sidebar.collapsed) 0f else 0.25f)),
                ) {
                    slots.sidebar?.invoke()
                }
            }
        }
        if (slots.footer != null) {
            MarkedItems(sidebar.collapsed) {
                ItemList(Modifier.padding(horizontal = rem(0.75f)), rem(0.5f)) { slots.footer.invoke() }
            }
        }
    }
}

@Composable
private fun ItemList(
    modifier: Modifier,
    space: Dp = rem(1f),
    content: @Composable () -> Unit,
) {
    val collapsed = LocalSidebar.current.collapsed
    // A new count for each way of showing, as the groups are told apart by their order.
    val groups = androidx.compose.runtime.remember(collapsed) { GroupCounter() }
    CompositionLocalProvider(LocalGroups provides groups) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(space)) { content() }
    }
}

@Composable
internal fun ShellDrawer(
    slots: ShellSlots,
    state: SidebarState,
    count: TabCount,
    page: RuiColors,
) {
    if (count.tabs.intValue > 0) {
        if (hasNativeTabBar && count.nested.intValue == 0) {
            // A sheet of the system is light or dark as the page is, not as the frame.
            return RuiThemeColors(page) { NativeMore(slots, state, count) }
        }
        return MoreSheet(slots, state, count)
    }
    val title = RuiTheme.labels.menu
    Drawer(state.open, { state.open = false }, title, side = DrawerSide.Start) {
        val drawer = SidebarContext(state, collapsed = false, inDrawer = true)
        CompositionLocalProvider(LocalSidebar provides drawer, LocalWordmarkSize provides 20f) {
            Box(Modifier.padding(horizontal = rem(0.5f))) { slots.header?.invoke() }
        }
        SidebarLists(slots, drawer, Modifier)
    }
}

/** What has no tab, from the bottom. */
@Composable
private fun MoreSheet(
    slots: ShellSlots,
    state: SidebarState,
    count: TabCount,
) {
    Drawer(state.open, { state.open = false }, RuiTheme.labels.more, side = DrawerSide.Bottom) {
        SidebarLists(slots, SidebarContext(state, false, inDrawer = true, ItemPlace.Sheet, count), Modifier)
    }
}

/** The page in its panel, tinted a little with the accent. */
@Composable
internal fun RowScope.ShellPage(
    colors: RuiColors,
    narrow: Boolean,
    besideSidebar: Boolean,
    /** What a bar over the page covers at the bottom. */
    under: Dp,
    scroll: Boolean,
    content: @Composable () -> Unit,
) {
    val shape = Radius.panel
    val border = mix(colors.foreground, if (colors.isDark) DARK_BORDER else LIGHT_BORDER, colors.background)
    val background =
        if (colors.isDark) colors.background else mix(colors.accent, PAGE_TINT, colors.background)
    val outer =
        if (narrow) {
            Modifier.padding(start = rem(0.5f), end = rem(0.5f), bottom = rem(0.5f))
        } else {
            Modifier.padding(start = rem(if (besideSidebar) 0f else 1f), end = rem(1f), bottom = rem(1f))
        }
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(outer)
            .surface(shape, background, border)
            .clip(shape),
        propagateMinConstraints = true,
    ) {
        RuiThemeColors(colors.copy(background = background)) {
            Content(colors.foreground, RuiTheme.typography.base) {
                val space = rem(if (narrow) 1f else 2f)
                // The panel stays put; what scrolls ends above the keyboard, so the field in use stays in sight.
                val padded = Modifier.padding(space).padding(bottom = under)
                if (scroll) {
                    ScrollArea(Modifier.imePadding()) { Box(padded) { content() } }
                } else {
                    Box(Modifier.imePadding().then(padded), propagateMinConstraints = true) { content() }
                }
            }
        }
    }
}
