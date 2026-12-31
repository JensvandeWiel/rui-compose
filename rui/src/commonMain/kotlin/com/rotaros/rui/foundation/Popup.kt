package com.rotaros.rui.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class PopupSide { Bottom, Top, End }

/** Next to the anchor, start edges aligned, on the other side when there is no room, and inside the window. */
internal class AnchorPosition(
    private val side: PopupSide,
    private val gap: Int,
    private val centered: Boolean,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val rtl = layoutDirection == LayoutDirection.Rtl
        val (width, height) = popupContentSize
        val start = if (rtl) anchorBounds.right - width else anchorBounds.left
        var x = if (centered) anchorBounds.center.x - width / 2 else start
        var y = anchorBounds.bottom + gap
        val above = anchorBounds.top - gap - height
        if (side == PopupSide.Bottom && y + height > windowSize.height && above >= 0) y = above
        if (side == PopupSide.Top) y = if (above >= 0) above else y
        if (side == PopupSide.End) {
            val after = anchorBounds.right + gap
            x = if (rtl || after + width > windowSize.width) anchorBounds.left - gap - width else after
            y = anchorBounds.center.y - height / 2
        }
        return IntOffset(
            x.coerceIn(0, (windowSize.width - width).coerceAtLeast(0)),
            y.coerceIn(0, (windowSize.height - height).coerceAtLeast(0)),
        )
    }
}

/** A fade in without movement; closing is at once. */
@Composable
internal fun Modifier.fadeIn(): Modifier {
    val alpha = remember { Animatable(0f) }
    val millis = RuiTheme.motion.duration
    val spec = RuiTheme.motion.spec<Float>(millis)
    LaunchedEffect(Unit) { alpha.animateTo(1f, spec) }
    return alpha(alpha.value)
}

/**
 * A popup at the composable around it. Put it in a `Box` with the trigger. Escape calls [onEscape]; a click
 * outside calls [onDismiss].
 */
@Composable
public fun AnchoredPopup(
    onDismiss: () -> Unit,
    onEscape: () -> Unit = onDismiss,
    side: PopupSide = PopupSide.Bottom,
    focusable: Boolean = true,
    centered: Boolean = false,
    content: @Composable () -> Unit,
) {
    val gap = with(LocalDensity.current) { rem(0.375f).roundToPx() }
    val position = remember(side, gap, centered) { AnchorPosition(side, gap, centered) }
    val focus = LocalFocusVisibility.current
    Popup(
        popupPositionProvider = position,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = focusable),
    ) {
        Box(
            Modifier
                .trackFocusVisibility(focus)
                .onPreviewKeyEvent {
                    val escape = it.type == KeyEventType.KeyDown && it.key == Key.Escape
                    if (escape) onEscape()
                    escape
                }.fadeIn(),
            propagateMinConstraints = true,
        ) {
            content()
        }
    }
}
