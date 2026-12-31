package com.rotaros.rui.window

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.rotaros.rui.components.WindowChrome
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.theme.RuiTheme
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import javax.swing.RootPaneContainer
import java.awt.Window as AwtWindow

internal val isMac = System.getProperty("os.name").startsWith("Mac")

private val macTopBar = 52.dp

// Where the three traffic lights of a window with a toolbar end, and a little air.
private val trafficLights = 88.dp

/** Lets the content run under a clear title bar. The traffic lights stay entirely AppKit's. */
internal fun AwtWindow.useMacTitleBar() {
    val root = (this as RootPaneContainer).rootPane
    root.putClientProperty("apple.awt.fullWindowContent", true)
    root.putClientProperty("apple.awt.transparentTitleBar", true)
    root.putClientProperty("apple.awt.windowTitleVisible", false)
}

private object AppKit {
    private val objc = NativeLibrary.getInstance("objc")
    private val send = objc.getFunction("objc_msgSend")

    private fun selector(name: String) = objc.getFunction("sel_registerName").invokePointer(arrayOf(name))

    fun message(
        target: Pointer,
        name: String,
        vararg arguments: Any?,
    ): Pointer? = send.invokePointer(arrayOf(target, selector(name), *arguments))

    fun newToolbar(): Pointer {
        val type = objc.getFunction("objc_getClass").invokePointer(arrayOf("NSToolbar"))
        return checkNotNull(message(checkNotNull(message(type, "alloc")), "init"))
    }

    /** AppKit only takes this on its main thread. */
    fun setToolbar(
        window: Pointer,
        toolbar: Pointer?,
    ) {
        val later = "performSelectorOnMainThread:withObject:waitUntilDone:"
        message(window, later, selector("setToolbar:"), toolbar, false)
    }
}

/** An empty toolbar, so macOS itself centres the traffic lights in a taller bar and rounds the window to match. */
@Composable
internal fun MacToolbar(
    window: AwtWindow,
    state: WindowState,
) {
    val toolbar = remember(window) { AppKit.newToolbar() }
    DisposableEffect(toolbar) { onDispose { AppKit.message(toolbar, "release") } }
    // In fullscreen the toolbar would be a bar of its own over the content.
    val fullscreen = state.placement == WindowPlacement.Fullscreen
    LaunchedEffect(window, fullscreen) {
        val handle = Pointer(MacNative.window(window))
        AppKit.setToolbar(handle, toolbar.takeUnless { fullscreen })
    }
}

internal class MacTitleBarChrome(
    private val window: AwtWindow,
    private val state: WindowState,
) : WindowChrome {
    @Composable
    override fun TopBar(content: @Composable RowScope.() -> Unit) {
        val colors = RuiTheme.colors
        val start = if (state.placement == WindowPlacement.Fullscreen) 0.dp else trafficLights
        Box(
            Modifier
                .fillMaxWidth()
                .height(macTopBar)
                // Only what no control in the bar took: a press moves the window, two clicks do what the user set.
                .pointerInput(window) {
                    detectTapGestures(
                        onDoubleTap = { MacNative.doubleClick(window) },
                    )
                }.pointerInput(window) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        awaitTouchSlopOrCancellation(down.id) { change, _ ->
                            change.consume()
                            MacNative.drag(window)
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = start),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Content(colors.foreground) { content() }
            }
        }
    }
}
