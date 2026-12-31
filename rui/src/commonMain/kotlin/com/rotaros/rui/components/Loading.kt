package com.rotaros.rui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalContentColor
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class LoadingVariant { Cursor, Spinner }

private const val TURN = 700
private const val SLOW_TURN = 2000
private const val BLINK = 1000
private const val FULL_CIRCLE = 360f
private const val ARC = 270f

/**
 * Something is loading. The `Cursor` is for a page or a large area, the `Spinner` for something small. A
 * [decorative] one is hidden from screen readers, where something else already says that work goes on.
 */
@Composable
public fun Loading(
    modifier: Modifier = Modifier,
    variant: LoadingVariant = LoadingVariant.Cursor,
    size: ControlSize = ControlSize.Md,
    label: String = RuiTheme.labels.loading,
    showLabel: Boolean = false,
    decorative: Boolean = false,
    accent: Color = Color.Unspecified,
) {
    val semantics =
        Modifier.clearAndSetSemantics {
            if (!decorative) {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            }
        }
    val still = variant == LoadingVariant.Cursor && RuiTheme.motion.reduced
    Column(
        modifier.then(semantics),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (variant == LoadingVariant.Spinner) {
            Spinner(size, accent.takeOrElse { LocalContentColor.current })
        } else {
            Cursor(size, accent.takeOrElse { RuiTheme.colors.accent })
        }
        if ((showLabel || still) && !decorative) {
            Label(label, style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
        }
    }
}

@Composable
private fun Spinner(
    size: ControlSize,
    color: Color,
) {
    val diameter =
        when (size) {
            ControlSize.Xs, ControlSize.Sm -> Metrics.icon
            ControlSize.Md -> rem(1.5f)
            ControlSize.Lg -> rem(2f)
        }
    val millis = if (RuiTheme.motion.reduced) SLOW_TURN else TURN
    val angle by rememberInfiniteTransition(label = "spinner")
        .animateFloat(0f, FULL_CIRCLE, infiniteRepeatable(tween(millis, easing = LinearEasing)), label = "turn")
    val stroke = Metrics.borderThick
    Canvas(Modifier.size(diameter)) {
        val width = stroke.toPx()
        drawArc(
            color,
            startAngle = angle,
            sweepAngle = ARC,
            useCenter = false,
            topLeft =
                androidx.compose.ui.geometry
                    .Offset(width / 2, width / 2),
            size =
                androidx.compose.ui.geometry
                    .Size(this.size.width - width, this.size.height - width),
            style = Stroke(width, cap = StrokeCap.Butt),
        )
    }
}

@Composable
private fun Cursor(
    size: ControlSize,
    color: Color,
) {
    val type = RuiTheme.typography
    val style =
        when (size) {
            ControlSize.Xs, ControlSize.Sm -> type.x2l
            ControlSize.Md -> type.x3l
            ControlSize.Lg -> type.x5l
        }
    val alpha by rememberInfiniteTransition(label = "cursor").animateFloat(
        1f,
        if (RuiTheme.motion.reduced) 1f else 0f,
        infiniteRepeatable(
            keyframes {
                durationMillis = BLINK
                1f at 0
                1f at BLINK / 2 - 1
                0f at BLINK / 2
            },
            RepeatMode.Restart,
        ),
        label = "blink",
    )
    Row(verticalAlignment = Alignment.Bottom) {
        Label("r", style = style.copy(fontFamily = type.mono))
        Box(
            Modifier
                .width(rem(style.fontSize.value / 32f))
                .height(rem(style.lineHeight.value / 16f))
                .alpha(alpha)
                .drawBehind {
                    val line = (this.size.height / 16).coerceAtLeast(1f) * 1.5f
                    drawRect(
                        color,
                        topLeft =
                            androidx.compose.ui.geometry
                                .Offset(0f, this.size.height * 0.8f - line),
                        size =
                            androidx.compose.ui.geometry
                                .Size(this.size.width, line),
                    )
                }.semantics {},
        )
    }
}
