package com.rotaros.rui.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.rotaros.rui.theme.RuiTheme
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.win32.StdCallLibrary
import java.awt.Window

private const val IMMERSIVE_DARK_MODE = 20
private const val BORDER_COLOR = 34

@Suppress("FunctionName", "ktlint:standard:function-naming")
internal interface Dwm : StdCallLibrary {
    fun DwmSetWindowAttribute(
        window: Pointer,
        attribute: Int,
        value: IntByReference,
        size: Int,
    ): Int
}

private val dwm: Dwm? by lazy {
    if (System.getProperty("os.name").startsWith("Windows")) Native.load("dwmapi", Dwm::class.java) else null
}

/** The line Windows 11 draws around a window, in the theme's colour. Older versions and other systems ignore it. */
@Composable
internal fun WindowEdge(window: Window) {
    val colors = RuiTheme.colors
    val edge = colors.border.compositeOver(colors.background)
    LaunchedEffect(window, edge, colors.isDark) {
        val api = dwm ?: return@LaunchedEffect
        val handle = Native.getWindowPointer(window)
        api.DwmSetWindowAttribute(
            handle,
            IMMERSIVE_DARK_MODE,
            IntByReference(if (colors.isDark) 1 else 0),
            Int.SIZE_BYTES,
        )
        api.DwmSetWindowAttribute(handle, BORDER_COLOR, IntByReference(edge.toColorRef()), Int.SIZE_BYTES)
    }
}

/** Windows orders the bytes as blue, green, red. */
private fun Color.toColorRef(): Int {
    val argb = toArgb()
    return (argb and 0x0000FF00) or ((argb shr 16) and 0xFF) or ((argb and 0xFF) shl 16)
}
