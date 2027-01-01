package com.rotaros.rui.window

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.DialogState
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import com.rotaros.rui.components.DialogWindows
import com.rotaros.rui.components.LocalDesktopSystem
import com.rotaros.rui.components.LocalDialogResizable
import com.rotaros.rui.components.LocalDialogWindows
import com.rotaros.rui.components.LocalNotifications
import com.rotaros.rui.components.LocalWindowChrome
import com.rotaros.rui.components.WindowChrome
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import dev.nucleusframework.window.AwtDecoratedWindowScope
import dev.nucleusframework.window.BasicTitleBar
import dev.nucleusframework.window.DecoratedDialog
import dev.nucleusframework.window.DecoratedWindow
import dev.nucleusframework.window.DialogTitleBar
import dev.nucleusframework.window.NucleusDecoratedWindowTheme
import dev.nucleusframework.window.TitleBarLayoutPolicy
import dev.nucleusframework.window.styling.TitleBarColors
import dev.nucleusframework.window.styling.TitleBarMetrics
import dev.nucleusframework.window.styling.TitleBarStyle
import java.awt.Dimension
import kotlin.math.abs

private val minimum = DpSize(480.dp, 360.dp)
private const val TALLEST_DIALOG = 36f

/**
 * A desktop window with the system's own caption buttons, snapping and shadow, around a title bar of rui. An
 * `AppShell` inside makes its top bar the title bar; content without one starts with a [RuiTitleBar]. Wrap the content
 * in a `RuiTheme`. With [notifications] a toast that comes while the window is minimized is also a desktop
 * notification.
 */
@Composable
public fun RuiWindow(
    onCloseRequest: () -> Unit,
    title: String,
    state: WindowState = rememberWindowState(),
    icon: Painter? = null,
    minimumSize: DpSize = minimum,
    notifications: Boolean = true,
    content: @Composable () -> Unit,
) {
    val frame: @Composable (WindowChrome, DialogWindows) -> Unit = { chrome, dialogs ->
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val tray =
            remember(state, title, icon) { TrayNotifications(state, title, icon?.toAwtImage(density, direction)) }
        // The tray icon is only there for the notifications, so it goes once the window is back.
        LaunchedEffect(tray) { snapshotFlow { state.isMinimized }.collect { if (!it) tray.remove() } }
        DisposableEffect(tray) { onDispose { tray.remove() } }
        CompositionLocalProvider(
            LocalWindowChrome provides chrome,
            LocalDialogWindows provides dialogs,
            LocalNotifications provides tray.takeIf { notifications },
        ) {
            Column(Modifier.fillMaxSize()) { content() }
        }
    }
    if (isMac) {
        Window(onCloseRequest = onCloseRequest, state = state, title = title, icon = icon) {
            remember(window) {
                window.useMacTitleBar()
                window.minimumSize = Dimension(minimumSize.width.value.toInt(), minimumSize.height.value.toInt())
            }
            MacToolbar(window, state)
            val system = remember(window) { MacSystem(window) }
            CompositionLocalProvider(LocalDesktopSystem provides system) {
                frame(remember(window, state) { MacTitleBarChrome(window, state) }, MacDialogs)
            }
        }
    } else {
        DecoratedWindow(
            onCloseRequest = onCloseRequest,
            state = state,
            title = title,
            icon = icon,
            minimumSize = minimumSize,
        ) {
            frame(remember(this) { TitleBarChrome(this) }, DecoratedDialogs)
        }
    }
}

/** The title bar for a window whose content has no `AppShell`. Put it first in the content of a [RuiWindow]. */
@Composable
public fun RuiTitleBar(title: String) {
    val chrome = LocalWindowChrome.current ?: return
    chrome.TopBar {
        Label(
            title,
            Modifier.padding(horizontal = rem(1f)),
            style = RuiTheme.typography.sm,
            weight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

// A dialog cannot be sized to its content up front, so it starts tall and then fits what was measured.
@Composable
internal fun startTall(state: DialogState) {
    val tallest = rem(TALLEST_DIALOG)
    remember(state) {
        if (!state.size.height.isSpecified) state.size = DpSize(state.size.width, tallest)
    }
}

@Composable
internal fun Fitted(
    state: DialogState,
    barHeight: Dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    var measured by remember { mutableStateOf(Dp.Unspecified) }
    // Also after the window reports its first size, which would undo an earlier fit.
    LaunchedEffect(measured, state.size) {
        if (measured.isSpecified && abs((state.size.height - barHeight - measured).value) > 1f) {
            state.size = DpSize(state.size.width, barHeight + measured)
        }
    }
    Box(Modifier.onSizeChanged { measured = with(density) { it.height.toDp() } }) { content() }
}

/** Dialogs with a title bar in the colours of the app. */
private object DecoratedDialogs : DialogWindows {
    @Composable
    override fun Window(
        title: String,
        state: DialogState,
        onClose: () -> Unit,
        onKey: (KeyEvent) -> Boolean,
        content: @Composable () -> Unit,
    ) {
        startTall(state)
        DecoratedDialog(onClose, state, title = title, resizable = LocalDialogResizable.current, onKeyEvent = onKey) {
            val colors = RuiTheme.colors
            val barHeight = rem(2.75f)
            val style = titleBarStyle(colors.surface, barHeight)
            NucleusDecoratedWindowTheme(isDark = colors.isDark, titleBarStyle = style) {
                Column {
                    DialogTitleBar(style = style) {
                        Label(
                            title,
                            Modifier.align(Alignment.CenterHorizontally),
                            RuiTheme.typography.sm,
                            colors.foreground,
                            FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                    Fitted(state, barHeight, content)
                }
            }
            // After the title bar, as in the main window.
            WindowEdge(window)
        }
    }
}

@Composable
private fun titleBarStyle(
    background: Color,
    height: Dp,
): TitleBarStyle {
    val foreground = RuiTheme.colors.foreground
    return TitleBarStyle(
        TitleBarColors(
            background = background,
            inactiveBackground = background,
            content = foreground,
            border = background,
            // Nucleus's own light icons are too faint on a surface of the app.
            controlButtonIconColor = foreground,
        ),
        TitleBarMetrics(height = height),
    )
}

private class TitleBarChrome(
    private val window: AwtDecoratedWindowScope,
) : WindowChrome {
    @Composable
    override fun TopBar(content: @Composable RowScope.() -> Unit) {
        val colors = RuiTheme.colors
        val style = titleBarStyle(Color.Transparent, rem(3f))
        NucleusDecoratedWindowTheme(isDark = colors.isDark, titleBarStyle = style) {
            with(window) {
                // The default policy gives the content the whole width and pushes the caption buttons off screen.
                BasicTitleBar(style = style, layoutPolicy = TitleBarLayoutPolicy.FillCenter) {
                    Row(
                        Modifier.align(Alignment.CenterHorizontally).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Content(colors.foreground) { content() }
                    }
                }
            }
        }
        // After the title bar: Nucleus paints the native window, edge included, with its transparent background.
        WindowEdge(window.window)
    }
}
