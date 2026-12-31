package com.rotaros.rui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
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
        PopupPanel(panel, Radius.panel) {
            ScrollArea {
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
}

/** Description, content and the buttons at the end, under a [header] where the window has no title bar. */
@Composable
internal fun DialogBody(
    dialog: DialogSpec,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
) {
    Column(modifier.padding(rem(1.5f)), verticalArrangement = Arrangement.spacedBy(rem(1f))) {
        header()
        if (dialog.description != null) Text(dialog.description, variant = TextVariant.Muted)
        dialog.content(this)
        if (dialog.actions != null) {
            FlowRow(
                Modifier.fillMaxWidth(),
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
 * does a click outside where the dialog is part of the page. It is at most [maxWidth] wide.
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
    content: @Composable ColumnScope.() -> Unit = {},
) {
    DialogHost(open, DialogSpec(title, description, onClose, true, maxWidth, modifier, actions, content, native))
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
