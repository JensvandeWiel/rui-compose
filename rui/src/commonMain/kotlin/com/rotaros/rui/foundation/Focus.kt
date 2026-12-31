package com.rotaros.rui.foundation

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.DelegatableNode
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme

/**
 * CSS `:focus-visible`, which Compose does not have: focus shows after the keyboard was used last, not after a
 * click or a tap.
 */
public class FocusVisibility {
    public var keyboard: Boolean by mutableStateOf(false)
}

public val LocalFocusVisibility: androidx.compose.runtime.ProvidableCompositionLocal<FocusVisibility> =
    staticCompositionLocalOf { FocusVisibility() }

private val navigationKeys =
    setOf(
        Key.Tab,
        Key.DirectionUp,
        Key.DirectionDown,
        Key.DirectionLeft,
        Key.DirectionRight,
        Key.MoveHome,
        Key.MoveEnd,
        Key.Enter,
        Key.Spacebar,
        Key.Escape,
    )

/** Put this on the root of a window or popup, so focus inside knows how the user got there. */
public fun Modifier.trackFocusVisibility(focus: FocusVisibility): Modifier =
    onPreviewKeyEvent {
        if (it.type == KeyEventType.KeyDown && it.key in navigationKeys) focus.keyboard = true
        false
    }.pointerInput(focus) {
        awaitPointerEventScope {
            while (true) {
                if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) focus.keyboard = false
            }
        }
    }

/** The accent outline around keyboard focus, outside the component unless [inset]. */
@Composable
public fun Modifier.focusRing(
    interactionSource: InteractionSource,
    shape: Shape,
    inset: Boolean = false,
): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    return outlineWhen(focused && LocalFocusVisibility.current.keyboard, shape, inset)
}

@Composable
public fun Modifier.outlineWhen(
    visible: Boolean,
    shape: Shape,
    inset: Boolean = false,
): Modifier {
    if (!visible) return this
    val color = RuiTheme.colors.accent
    val width = Metrics.focusWidth
    val offset = Metrics.focusOffset
    return drawWithContent {
        drawContent()
        val stroke = width.toPx()
        val grow = if (inset) -stroke / 2 else offset.toPx() + stroke / 2
        val outline = shape.createOutline(Size(size.width + 2 * grow, size.height + 2 * grow), layoutDirection, this)
        translate(-grow, -grow) {
            val round = (outline as? Outline.Rounded)?.roundRect
            if (round == null) {
                drawOutline(outline, color, style = Stroke(stroke))
            } else {
                drawPath(Path().apply { addRoundRect(round) }, color, style = Stroke(stroke))
            }
        }
        Offset.Zero
    }
}

/** No ripple and no pressed overlay: components draw their own states. */
internal object NoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}

    override fun hashCode(): Int = -1

    override fun equals(other: Any?): Boolean = other === this
}
