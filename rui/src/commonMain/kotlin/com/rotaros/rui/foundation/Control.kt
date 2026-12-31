package com.rotaros.rui.foundation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme

/** Background and border of a box, in one shape. */
@Composable
public fun Modifier.surface(
    shape: Shape,
    color: Color = Color.Unspecified,
    border: Color = Color.Unspecified,
): Modifier {
    var result = this
    if (color != Color.Unspecified) result = result.background(color, shape)
    if (border != Color.Unspecified) result = result.border(Metrics.border, border, shape)
    return result
}

/** A colour that fades to its next value, over the theme's duration. */
@Composable
public fun fade(target: Color): Color {
    val color by animateColorAsState(target, RuiTheme.motion.spec(), label = "fade")
    return color
}

public fun Modifier.dimmed(enabled: Boolean): Modifier = if (enabled) this else alpha(Metrics.DISABLED_ALPHA)

/** Whether the pointer is over a control that can be used. */
@Composable
public fun MutableInteractionSource.hovered(enabled: Boolean = true): Boolean {
    val hovered by collectIsHoveredAsState()
    return hovered && enabled
}

/**
 * The behaviour every clickable control shares: keyboard, hover, pointer and focus ring. Draw the control after
 * this in the chain.
 */
@Composable
public fun Modifier.control(
    interactionSource: MutableInteractionSource,
    shape: Shape,
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    insetRing: Boolean = false,
    onClick: () -> Unit,
): Modifier =
    focusRing(interactionSource, shape, insetRing)
        .hoverable(interactionSource, enabled)
        .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = onClick,
        )
