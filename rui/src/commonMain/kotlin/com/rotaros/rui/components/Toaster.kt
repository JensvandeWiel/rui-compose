package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.fadeIn
import com.rotaros.rui.foundation.trackFocusVisibility
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private object BottomEnd : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) windowSize.width - popupContentSize.width else 0
        return IntOffset(x, windowSize.height - popupContentSize.height)
    }
}

private const val LIMIT = 5
private const val STACK_ABOVE = 3

/**
 * Shows the messages of [state] in the bottom corner, at most [limit] at once. With more than [stackAbove] they
 * stack behind the newest one; hover or focus slides them out. While the app is out of sight a new message also
 * goes to [LocalNotifications], and no message goes away. Put one at the root of the app.
 */
@Composable
public fun Toaster(
    state: ToasterState,
    limit: Int = LIMIT,
    stackAbove: Int = STACK_ABOVE,
) {
    val notifications = LocalNotifications.current
    SideEffect { state.notifications = notifications }
    if (state.toasts.isEmpty()) return
    val focus = LocalFocusVisibility.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    val attended = hovered || focused
    Popup(BottomEnd) {
        val shown = state.toasts.takeLast(limit)
        ToastStack(
            shown,
            open = shown.size <= stackAbove || attended,
            Modifier
                .trackFocusVisibility(focus)
                .padding(rem(1f))
                .width(rem(22f))
                .hoverable(source)
                .onFocusChanged { focused = it.hasFocus },
        ) { toast, content ->
            ToastCard(toast, attended, content) { state.dismiss(toast) }
        }
    }
}

@Composable
private fun ToastCard(
    toast: Toast,
    attended: Boolean,
    content: () -> Float,
    onClose: () -> Unit,
) {
    // They stay while the pointer or focus is on them, or while nobody can see them.
    val notifications = LocalNotifications.current
    LaunchedEffect(attended, notifications) {
        if (attended || toast.millis == 0L) return@LaunchedEffect
        snapshotFlow { notifications?.away == true }.collectLatest { away ->
            if (away) return@collectLatest
            delay(toast.millis)
            onClose()
        }
    }
    val labels = RuiTheme.labels
    PopupPanel(Modifier.fadeIn().semantics { liveRegion = LiveRegionMode.Polite }) {
        Row(
            Modifier.graphicsLayer { alpha = content() }.padding(rem(0.875f)),
            horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
            verticalAlignment = Alignment.Top,
        ) {
            val (icon, word) =
                when (toast.tone) {
                    Tone.Success -> RuiIcons.CircleCheck to labels.success
                    Tone.Warning -> RuiIcons.TriangleAlert to labels.warning
                    Tone.Error -> RuiIcons.CircleAlert to labels.error
                    else -> RuiIcons.Info to labels.info
                }
            Icon(icon, label = word, tint = toast.tone.color)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(rem(0.25f))) {
                Label(toast.title, weight = FontWeight.Medium)
                toast.description?.let { Label(it, color = RuiTheme.colors.mutedForeground) }
                toast.actionLabel?.let {
                    Button(
                        it,
                        {
                            toast.onAction()
                            onClose()
                        },
                        variant = ButtonVariant.Outline,
                        size = ControlSize.Sm,
                    )
                }
            }
            IconButton(RuiIcons.X, labels.close, onClose, size = ControlSize.Sm)
        }
    }
}
