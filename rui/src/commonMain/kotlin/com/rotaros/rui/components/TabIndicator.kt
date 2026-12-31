package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Where a tab is in its list. */
internal class TabPlace(
    val offset: Offset,
    val size: Size,
)

@Composable
internal fun Modifier.tabIndicator(
    target: TabPlace?,
    vertical: Boolean,
    variant: TabsVariant,
): Modifier {
    val spec = RuiTheme.motion.spec<Float>()
    val start by animateFloatAsState(
        (if (vertical) target?.offset?.y else target?.offset?.x) ?: 0f,
        spec,
        label = "start",
    )
    val length by animateFloatAsState(
        (if (vertical) target?.size?.height else target?.size?.width) ?: 0f,
        spec,
        label = "length",
    )
    val colors = RuiTheme.colors
    val thick = Metrics.borderThick
    val thin = Metrics.border
    val bar = rem(0.1875f)
    val short = rem(if (vertical) 1f else 1.5f)
    val inset = rem(0.25f)
    return drawWithContent {
        val ltr = layoutDirection == LayoutDirection.Ltr
        if (variant == TabsVariant.Line) {
            val line = thick.toPx()
            val edge = thin.toPx() / 2
            if (vertical) {
                val x = if (ltr) edge else size.width - edge
                drawLine(colors.border, Offset(x, 0f), Offset(x, size.height), thin.toPx())
            } else {
                val y = size.height - edge
                drawLine(colors.border, Offset(0f, y), Offset(size.width, y), thin.toPx())
            }
            drawContent()
            if (target == null) return@drawWithContent
            if (vertical) {
                val x = if (ltr) line / 2 else size.width - line / 2
                drawLine(colors.accent, Offset(x, start), Offset(x, start + length), line)
            } else {
                val y = size.height - line / 2
                drawLine(colors.accent, Offset(start, y), Offset(start + length, y), line)
            }
        } else {
            drawContent()
            if (target == null) return@drawWithContent
            val width = bar.toPx()
            val corner = CornerRadius(width)
            if (vertical) {
                val x = if (ltr) inset.toPx() else size.width - inset.toPx() - width
                val y = start + (length - short.toPx()) / 2
                drawRoundRect(colors.accent, Offset(x, y), Size(width, short.toPx()), corner)
            } else {
                val x = start + (length - short.toPx()) / 2
                val y = size.height - inset.toPx() - width
                drawRoundRect(colors.accent, Offset(x, y), Size(short.toPx(), width), corner)
            }
        }
    }
}
