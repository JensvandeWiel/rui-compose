package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

/** Where the items of a sidebar stand: beside the page, in the bar at the bottom, or in the sheet behind More, or in a system's own list. */
internal enum class ItemPlace { Side, Bar, Sheet, Native }

/** What the items of an [AppShell] told its tab bar. */
internal class TabCount {
    val tabs = mutableIntStateOf(0)

    /** Items without a tab of their own, which More holds. */
    val others = mutableIntStateOf(0)
    val currentElsewhere = mutableIntStateOf(0)

    /** Items with pages under them, which a system's list cannot show. */
    val nested = mutableIntStateOf(0)

    /** Filled only where the system draws the bar. */
    val native = nativeTabList()
}

/** Counts the items a group shows in the sheet, as a heading over none would be left. */
internal val LocalShownItems = compositionLocalOf<MutableIntState?> { null }

/** Adds one to [count] for as long as the caller is shown. */
@Composable
internal fun Counted(count: MutableIntState?) {
    if (count == null) return
    DisposableEffect(count) {
        count.intValue++
        onDispose { count.intValue-- }
    }
}

/**
 * The bar at the bottom of a narrow [AppShell]: the items marked as tabs, and More for the rest. It stays composed
 * while the keyboard is up or there are no tabs, as that is how its items are counted.
 */
@Composable
internal fun ShellTabs(
    slots: ShellSlots,
    state: SidebarState,
    count: TabCount,
) {
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val tabbed = count.tabs.intValue > 0
    val context = SidebarContext(state, collapsed = false, inDrawer = true, ItemPlace.Bar, count)
    val frame =
        when {
            typing -> Modifier.height(rem(0f)).clipToBounds().clearAndSetSemantics {}
            tabbed -> Modifier.padding(start = rem(0.5f), end = rem(0.5f), bottom = rem(0.25f))
            else -> Modifier
        }
    TabRow(rem(0.25f), frame.fillMaxWidth()) {
        CompositionLocalProvider(
            LocalSidebar provides context,
            LocalNativeTabs provides count.native.takeIf { hasNativeTabBar },
        ) {
            slots.sidebar?.invoke()
            if (tabbed && (count.others.intValue > 0 || slots.footer != null)) {
                TabButton(
                    RuiTheme.labels.more,
                    RuiIcons.Ellipsis,
                    { state.open = true },
                    current = count.currentElsewhere.intValue > 0,
                )
            }
        }
    }
}

@Composable
internal fun TabButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    current: Boolean,
    enabled: Boolean = true,
) {
    val native = LocalNativeTabs.current
    if (native != null) return NativeTabEntry(native, label, icon, current, onClick)
    val source = remember { MutableInteractionSource() }
    val hovered = source.hovered(enabled)
    val colors = RuiTheme.colors
    val tint =
        when {
            current -> colors.foreground.copy(alpha = RuiColors.TINT_SELECTED)
            hovered -> colors.hoverTint
            else -> Color.Transparent
        }
    val foreground = fade(if (current || hovered) colors.foreground else colors.mutedForeground)
    Stack(
        Modifier
            .heightIn(min = rem(3.5f))
            .dimmed(enabled)
            .control(source, Radius.md, enabled, insetRing = true, onClick = onClick)
            .semantics {
                selected = current
                role = Role.Tab
            }.surface(Radius.md, fade(tint))
            .padding(horizontal = rem(0.25f), vertical = rem(0.375f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.25f), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box { Icon(icon, Modifier.size(rem(1.25f)), tint = foreground) }
        // Weight as well as colour tells the current one apart.
        Label(
            label,
            style = RuiTheme.typography.xs,
            color = foreground,
            weight = if (current) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}
