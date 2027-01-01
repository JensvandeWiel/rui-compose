package com.rotaros.rui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.LocalContentColor
import com.rotaros.rui.foundation.PopupSide
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiTypography
import com.rotaros.rui.theme.rem

/** Items that belong together, under an optional heading. Items always stand in a group. */
@Composable
public fun SidebarGroup(
    label: String? = null,
    content: @Composable () -> Unit,
) {
    val sidebar = LocalSidebar.current
    // The bar has no room for groups, only for their items.
    if (sidebar.place == ItemPlace.Bar) return content()
    if (sidebar.place == ItemPlace.Native) {
        return CompositionLocalProvider(LocalNativeGroup provides label, content = content)
    }
    val shownItems = remember { mutableIntStateOf(0) }
    val collapsed = sidebar.collapsed
    val groups = LocalGroups.current
    val first = remember(groups) { groups.count++ == 0 }
    // Collapsed there are no headings, so a line tells the groups apart.
    val line = if (collapsed && !first) RuiTheme.colors.border else null
    val space = rem(1f)
    val separator =
        if (line == null) {
            Modifier
        } else {
            Modifier
                .padding(top = space)
                .drawBehind { drawLine(line, Offset(0f, -space.toPx()), Offset(size.width, -space.toPx())) }
        }
    Column(separator) {
        val motion = RuiTheme.motion
        AnimatedVisibility(
            label != null && !collapsed && (sidebar.place == ItemPlace.Side || shownItems.intValue > 0),
            enter = expandVertically(motion.spec()) + fadeIn(motion.spec()),
            exit = shrinkVertically(motion.spec()) + fadeOut(motion.spec()),
        ) {
            GroupLabel(label.orEmpty())
        }
        CompositionLocalProvider(LocalShownItems provides shownItems) {
            Column(verticalArrangement = Arrangement.spacedBy(rem(0.25f))) { content() }
        }
    }
}

@Composable
internal fun GroupLabel(
    text: String,
    modifier: Modifier = Modifier,
    inset: Dp = rem(0.75f),
) {
    val type = RuiTheme.typography
    com.rotaros.rui.foundation.Label(
        text.uppercase(),
        modifier.padding(start = inset, end = inset, bottom = rem(0.25f)).semantics { heading() },
        type.xs.copy(fontFamily = type.mono, lineHeight = type.sm.lineHeight, letterSpacing = RuiTypography.caps),
        RuiTheme.colors.mutedForeground,
        maxLines = 1,
    )
}

/**
 * One entry in a [SidebarGroup]: a page with [current], or an action. With [subItems] it opens them. Collapsed only
 * the icon shows, and the name comes as a tooltip.
 *
 * On a narrow screen an item with [tab] stands in a bar at the bottom of the [AppShell], and the others are behind
 * its More button. Mark at most four. With no item marked, the sidebar opens as a drawer instead.
 */
@Composable
public fun SidebarItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit = {},
    current: Boolean = false,
    enabled: Boolean = true,
    end: (@Composable () -> Unit)? = null,
    holdsCurrent: Boolean = false,
    subItems: (@Composable () -> Unit)? = null,
    tab: Boolean = false,
) {
    val sidebar = LocalSidebar.current
    if (sidebar.place == ItemPlace.Bar) {
        val here = current || holdsCurrent
        Counted(if (tab) sidebar.count?.tabs else sidebar.count?.others)
        Counted(if (here && !tab) sidebar.count?.currentElsewhere else null)
        Counted(if (subItems != null) sidebar.count?.nested else null)
        if (tab) {
            TabButton(label, icon, {
                onClick()
                // What is under the item is in the sheet.
                sidebar.state.open = subItems != null
            }, here, enabled)
        }
        return
    }
    if (sidebar.place == ItemPlace.Native) {
        if (!tab) {
            NativeRowEntry(label, icon, current) {
                onClick()
                sidebar.chosen()
            }
        }
        return
    }
    if (sidebar.place == ItemPlace.Sheet && tab && subItems == null) return
    Counted(LocalShownItems.current)
    var open by remember { mutableStateOf(holdsCurrent) }
    val shown = open && !sidebar.collapsed
    val click = {
        onClick()
        if (subItems == null) {
            sidebar.chosen()
        } else if (sidebar.collapsed) {
            // A collapsed sidebar has no room for what is under the item.
            sidebar.state.collapsed = false
            open = true
        } else {
            open = !open
        }
    }
    val control: @Composable () -> Unit = {
        SidebarControl(
            click,
            current = current || (holdsCurrent && !shown),
            enabled = enabled,
            name = label.takeIf { sidebar.collapsed },
        ) {
            ItemIcon(icon)
            ItemRest(sidebar.collapsed) {
                ItemText(label, Modifier.weight(1f))
                end?.invoke()
                if (subItems != null) Icon(if (shown) RuiIcons.ChevronDown else RuiIcons.ChevronRight)
            }
        }
    }
    if (sidebar.collapsed) Tooltip(label, side = PopupSide.End, content = control) else control()
    if (subItems != null) SubItems(shown, subItems)
}

@Composable
internal fun ItemIcon(icon: ImageVector) {
    Box(Modifier.size(rem(1.25f))) { Icon(icon, Modifier.size(rem(1.25f)), tint = LocalContentColor.current) }
}

/** What is in an item after its icon. It fades and is clipped as the sidebar narrows. */
@Composable
internal fun RowScope.ItemRest(
    collapsed: Boolean,
    content: @Composable RowScope.() -> Unit,
) {
    val shown by animateFloatAsState(if (collapsed) 0f else 1f, RuiTheme.motion.spec(), label = "rest")
    Row(
        Modifier
            .weight(1f)
            .clipToBounds()
            .alpha(shown)
            .padding(start = rem(0.75f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
internal fun ItemText(
    text: String,
    modifier: Modifier,
    weight: FontWeight = FontWeight.Medium,
) {
    androidx.compose.foundation.text.BasicText(
        text,
        modifier,
        RuiTheme.typography.sm.copy(color = LocalContentColor.current, fontWeight = weight),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
    )
}
