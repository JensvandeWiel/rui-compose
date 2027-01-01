package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.rotaros.rui.foundation.Overlay
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** What a dialog shows, wherever it opens. */
internal class DialogSpec(
    val title: String,
    val description: String?,
    val onClose: () -> Unit,
    /** Has a cross, and closes on a click outside. */
    val dismissible: Boolean,
    val maxWidth: Dp,
    val modifier: Modifier,
    val actions: (@Composable RowScope.() -> Unit)?,
    val content: @Composable ColumnScope.() -> Unit,
    val native: Boolean,
    val height: Dp = Dp.Unspecified,
    val resizable: Boolean = false,
    val scroll: Boolean = true,
)

private fun DialogSpec.sized(
    height: Dp,
    resizable: Boolean,
    scroll: Boolean,
) = DialogSpec(
    title,
    description,
    onClose,
    dismissible,
    maxWidth,
    modifier,
    actions,
    content,
    native,
    height,
    resizable,
    scroll,
)

/** A window of its own on desktop, a layer over the page elsewhere. */
@Composable
internal expect fun DialogHost(
    open: Boolean,
    dialog: DialogSpec,
)

@Composable
internal fun OverlayDialog(
    open: Boolean,
    dialog: DialogSpec,
) {
    Overlay(open, dialog.onClose, dismissOnOutside = dialog.dismissible) {
        val panel =
            dialog.modifier
                .safeDrawingPadding()
                .padding(rem(1f))
                .widthIn(max = dialog.maxWidth)
                // A press on the panel must not reach the backdrop, which closes.
                .pointerInput(Unit) { detectTapGestures {} }
                .semantics {
                    paneTitle = dialog.title
                    isTraversalGroup = true
                }
        val tall = if (dialog.height.isSpecified) Modifier.height(dialog.height) else Modifier
        PopupPanel(panel.then(tall), Radius.panel) {
            DialogBody(dialog) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(rem(1f))) {
                    Heading(dialog.title, Modifier.weight(1f), HeadingScale.Md)
                    if (dialog.dismissible) {
                        IconButton(RuiIcons.X, RuiTheme.labels.close, dialog.onClose, size = ControlSize.Sm)
                    }
                }
            }
        }
    }
}

/**
 * Description, content and the buttons at the end, under a [header] where the window has no title bar. The content
 * scrolls when it does not fit, so the buttons stay in view.
 */
@Composable
internal fun DialogBody(
    dialog: DialogSpec,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    // With a height of its own the content takes what is left, and otherwise only what it needs.
    val fill = dialog.height.isSpecified || dialog.resizable
    val side = Modifier.padding(horizontal = rem(1.5f))
    val gap = Arrangement.spacedBy(rem(1f))
    Column(modifier.padding(vertical = rem(1.5f)), verticalArrangement = gap) {
        // Not there at all when empty, or it would still take a gap.
        if (header != null || dialog.description != null) {
            Column(side, verticalArrangement = gap) {
                header?.invoke()
                if (dialog.description != null) Text(dialog.description, variant = TextVariant.Muted)
            }
        }
        val rest = Modifier.weight(1f, fill = fill)
        // The padding is inside what scrolls, so a focus ring at the edge is not cut off.
        val content: @Composable () -> Unit = {
            Column(side.fillMaxWidth().padding(vertical = rem(0.25f)), verticalArrangement = gap) {
                dialog.content(this)
            }
        }
        if (dialog.scroll) {
            ScrollArea(rest) { content() }
        } else {
            Column(rest) { content() }
        }
        if (dialog.actions != null) {
            FlowRow(
                side.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f), Alignment.End),
                verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
            ) {
                dialog.actions.invoke(this)
            }
        }
    }
}

/**
 * A question or a task over the page: its own window on desktop. Escape and the cross call [onClose], and so
 * does a click outside where the dialog is part of the page. It is at most [maxWidth] wide, and as high as its
 * content unless [height] says otherwise. A [resizable] window can be dragged larger, on desktop. Without [scroll]
 * the content lays out in the room there is, such as a list with `Modifier.weight(1f)`; the buttons stay in view
 * either way.
 */
@Composable
public fun Dialog(
    open: Boolean,
    onClose: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    native: Boolean = RuiTheme.nativeControls,
    maxWidth: Dp = rem(32f),
    height: Dp = Dp.Unspecified,
    resizable: Boolean = false,
    scroll: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val spec = DialogSpec(title, description, onClose, true, maxWidth, modifier, actions, content, native)
    DialogHost(open, spec.sized(height, resizable, scroll))
}

/** A question that needs an answer: it does not close on a click outside, and has no cross of its own. */
@Composable
public fun AlertDialog(
    open: Boolean,
    title: String,
    description: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String = RuiTheme.labels.cancel,
    danger: Boolean = false,
    loading: Boolean = false,
    native: Boolean = RuiTheme.nativeControls,
) {
    // The system's alert cannot show work going on, so while loading it is the one of rui.
    if (native && hasSystemPopups() && !loading) {
        if (open) NativeAlert(title, description, confirmLabel, cancelLabel, danger, onConfirm, onCancel)
        return
    }
    val actions: @Composable RowScope.() -> Unit = {
        Button(cancelLabel, onCancel, variant = ButtonVariant.Outline)
        val variant = if (danger) ButtonVariant.Danger else ButtonVariant.Accent
        Button(confirmLabel, onConfirm, variant = variant, loading = loading)
    }
    DialogHost(open, DialogSpec(title, description, onCancel, false, rem(28f), modifier, actions, {}, false))
}
