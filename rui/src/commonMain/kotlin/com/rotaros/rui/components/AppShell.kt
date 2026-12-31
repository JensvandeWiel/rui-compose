package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiThemeColors
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.shellColors

private const val NARROW = 48f
private const val DARK = 0.5f

// A status bar this high has an island, with much room under the clock and the battery.
private const val ISLAND = 3.5f
private const val TUCK = 1.25f

/** Whether the top row of a shell may reach up into the room under the status bar. */
internal expect val tuckTopBar: Boolean

/** What the parts of the frame of an [AppShell] are. */
internal class ShellSlots(
    val header: (@Composable () -> Unit)?,
    val collapsedHeader: (@Composable () -> Unit)?,
    val sidebar: (@Composable () -> Unit)?,
    val footer: (@Composable () -> Unit)?,
    val topbarStart: (@Composable RowScope.() -> Unit)?,
    val topbarCenter: (@Composable () -> Unit)?,
    val topbarEnd: (@Composable RowScope.() -> Unit)?,
)

/**
 * The frame of an app: a sidebar, a top bar and the page in a floating panel, which scrolls. Without [scroll] the page
 * gets the panel's height, for a lazy list or a header that stays. The sidebar takes
 * `SidebarGroup`s with `SidebarItem`s; [header] and [footer] stand above and below them. On a narrow screen the
 * items marked as tabs stand in a bar at the bottom, or without any the sidebar opens as a drawer. In a decorated window the top row is the title bar.
 */
@Composable
public fun AppShell(
    modifier: Modifier = Modifier,
    state: SidebarState = rememberSidebarState(),
    glow: Boolean = true,
    hueShift: Boolean = true,
    accent: Color = Color.Unspecified,
    header: (@Composable () -> Unit)? = null,
    collapsedHeader: (@Composable () -> Unit)? = null,
    sidebar: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    topbarStart: (@Composable RowScope.() -> Unit)? = null,
    topbarCenter: (@Composable () -> Unit)? = null,
    topbarEnd: (@Composable RowScope.() -> Unit)? = null,
    scroll: Boolean = true,
    content: @Composable () -> Unit,
) {
    val page = if (accent == Color.Unspecified) RuiTheme.colors else RuiTheme.colors.withAccent(accent)
    // The cursor of a wordmark keeps the colour of the page's theme.
    val shell = if (accent == Color.Unspecified) shellColors() else shellColors(accent)
    val frame = shell.copy(accentDecor = page.accentDecor)
    val slots = ShellSlots(header, collapsedHeader, sidebar, footer, topbarStart, topbarCenter, topbarEnd)
    val chrome = LocalWindowChrome.current
    if (chrome == null) SystemBarIcons(onDark = frame.background.luminance() < DARK)
    RuiThemeColors(frame) {
        val backdrop =
            if (glow && !RuiTheme.lowGraphics) {
                Modifier.frameBackdrop(frame.background, frame.accent, hueShift)
            } else {
                Modifier.background(frame.background)
            }
        BoxWithConstraints(modifier.fillMaxSize().then(backdrop)) {
            val narrow = maxWidth < rem(NARROW)
            // Else a drawer left open would come back when the screen gets narrow again.
            LaunchedEffect(narrow) { if (!narrow) state.open = false }
            val wide = SidebarContext(state, state.collapsed, inDrawer = false)
            val count = remember { TabCount() }
            val tabbed = narrow && count.tabs.intValue > 0
            val native = tabbed && hasNativeTabBar
            // With the menu gone to the bottom, a top bar may have nothing left to show.
            val bare = tabbed && chrome == null && topbarStart == null && topbarCenter == null && topbarEnd == null
            // Not the keyboard: it lies over the frame, and only what scrolls in the page makes room for it. The system's
            // tab bar reaches the edge of the screen, and the page runs under it.
            val screen = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            val status = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
            val tucked = tuckTopBar && narrow && !bare && topbarCenter == null && status >= rem(ISLAND)
            val insets =
                (if (native) screen.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal) else screen)
                    .exclude(WindowInsets(top = if (tucked) rem(TUCK) else rem(0f)))
            Column(if (chrome == null) Modifier.windowInsetsPadding(insets) else Modifier) {
                val below = narrow && topbarCenter != null
                val bar: @Composable RowScope.() -> Unit = { ShellBar(slots, wide, narrow, compact = below, tabbed) }
                if (chrome != null) {
                    chrome.TopBar(bar)
                } else if (!bare) {
                    PlainTopBar(bar)
                }
                if (below) ShellBarBelow(topbarCenter, titled = chrome != null)
                Row(Modifier.weight(1f)) {
                    if (sidebar != null && !narrow) ShellSidebar(slots, wide)
                    val under = if (native) nativeTabBarHeight() else rem(0f)
                    ShellPage(page, narrow, sidebar != null && !narrow, under, scroll, content)
                }
                if (sidebar != null && narrow) ShellTabs(slots, state, count)
            }
            // It lies over the page, so it takes the page's colours and not the frame's.
            if (native) {
                RuiThemeColors(page) {
                    NativeTabBar(count.native, Modifier.align(Alignment.BottomCenter).fillMaxWidth())
                }
            }
            if (sidebar != null && narrow) ShellDrawer(slots, state, count, page)
        }
    }
}
