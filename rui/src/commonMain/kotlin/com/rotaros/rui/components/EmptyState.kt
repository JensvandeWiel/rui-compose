package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.oklch
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.shellColors
import com.rotaros.rui.theme.toOklch

private const val GLOW_LIGHTNESS = 0.65f
private const val GLOW_SHARE = 0.22f

/** There is nothing here yet: says why, and what to do about it. */
@Deprecated("Will be removed. Use Text, with a Button under it for the next step.")
@Composable
public fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val edge = RuiTheme.colors.borderStrong
    val (_, chroma, hue) = shellColors().accent.toOklch()
    val glow = oklch(GLOW_LIGHTNESS, chroma, hue, GLOW_SHARE)
    val corner = rem(1.5f)
    val line = Metrics.border
    val radius = rem(8.125f)
    val above = rem(1.25f)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .drawBehind {
                val center = Offset(size.width / 2, -above.toPx())
                val light = Brush.radialGradient(listOf(glow, glow.copy(alpha = 0f)), center, radius.toPx())
                drawCircle(light, radius.toPx(), center)
                val dashes = PathEffect.dashPathEffect(floatArrayOf(line.toPx() * 3, line.toPx() * 3))
                val stroke = Stroke(line.toPx(), pathEffect = dashes)
                val inset = Offset(line.toPx() / 2, line.toPx() / 2)
                val box = Size(size.width - line.toPx(), size.height - line.toPx())
                drawRoundRect(edge, inset, box, CornerRadius(corner.toPx()), stroke)
            }.padding(horizontal = rem(1.5f), vertical = rem(3f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val muted = RuiTheme.colors.mutedForeground
        icon?.let { Icon(it, Modifier.size(rem(2f)), tint = muted) }
        Label(
            title,
            Modifier.semantics { heading() },
            RuiTheme.typography.base,
            weight = FontWeight.Medium,
            align = TextAlign.Center,
        )
        if (description != null) {
            val width = Modifier.widthIn(max = rem(22.5f))
            Label(description, width, RuiTheme.typography.sm, muted, align = TextAlign.Center)
        }
        if (actions != null) {
            FlowRow(Modifier.padding(top = rem(0.75f)), horizontalArrangement = Arrangement.spacedBy(rem(0.5f))) {
                actions()
            }
        }
    }
}
