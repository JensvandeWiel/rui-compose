package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.foundation.Overlay
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class DrawerSide { Start, End, Bottom }

/** A panel that slides in from a side, for details or a form beside the page. */
@Composable
public fun Drawer(
    open: Boolean,
    onClose: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    side: DrawerSide = DrawerSide.End,
    actions: (@Composable RowScope.() -> Unit)? = null,
    /** Leaves the title unseen, for content with a heading of its own. It still names the drawer. */
    hideTitle: Boolean = false,
    native: Boolean = RuiTheme.nativeControls,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The system has a sheet from the bottom, and nothing for the sides.
    if (native && hasSystemControls && side == DrawerSide.Bottom) {
        if (open) {
            NativeContentSheet(onClose, dismissible = true) {
                Column(Modifier.padding(rem(1.5f)), verticalArrangement = Arrangement.spacedBy(rem(1f))) {
                    if (!hideTitle) Heading(title, scale = HeadingScale.Md)
                    ScrollArea(Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(rem(1f)), content = content)
                    }
                    if (actions != null) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(rem(0.5f), Alignment.End),
                            content = actions,
                        )
                    }
                }
            }
        }
        return
    }
    val alignment =
        when (side) {
            DrawerSide.Start -> Alignment.CenterStart
            DrawerSide.End -> Alignment.CenterEnd
            DrawerSide.Bottom -> Alignment.BottomCenter
        }
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    Overlay(open, onClose, alignment = alignment, millis = RuiTheme.motion.slide) { progress ->
        val size =
            if (side == DrawerSide.Bottom) {
                Modifier.fillMaxWidth().heightIn(max = rem(32f))
            } else {
                Modifier.fillMaxHeight().widthIn(max = rem(28f)).fillMaxWidth()
            }
        val slide =
            Modifier.graphicsLayer {
                val closed = 1f - progress
                val sign = if ((side == DrawerSide.Start) == mirrored) 1 else -1
                if (side == DrawerSide.Bottom) {
                    translationY = closed * this.size.height
                } else {
                    translationX = closed * this.size.width * sign
                }
            }
        PopupPanel(
            modifier
                // Under the status bar, and on to the bottom edge of the screen.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .then(size)
                .then(slide)
                .pointerInput(Unit) { detectTapGestures {} }
                .semantics { paneTitle = title },
            RectangleShape,
        ) {
            val inside = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            Column(
                Modifier.windowInsetsPadding(inside).padding(rem(1.5f)),
                verticalArrangement = Arrangement.spacedBy(rem(1f)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hideTitle) Spacer(Modifier.weight(1f)) else Heading(title, Modifier.weight(1f), HeadingScale.Md)
                    IconButton(RuiIcons.X, RuiTheme.labels.close, onClose, size = ControlSize.Sm)
                }
                ScrollArea(Modifier.weight(1f, fill = side != DrawerSide.Bottom)) {
                    Column(verticalArrangement = Arrangement.spacedBy(rem(1f)), content = content)
                }
                if (actions != null) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(rem(0.5f), Alignment.End),
                        content = actions,
                    )
                }
            }
        }
    }
}
