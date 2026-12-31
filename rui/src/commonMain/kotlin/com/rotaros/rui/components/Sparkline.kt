package com.rotaros.rui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.rem

private const val FILL = 0.25f
private const val MIDDLE_ALPHA = 0.6f

/** A smooth line through the points, without overshooting them sideways. */
internal fun Path.smoothThrough(points: List<Offset>) {
    moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val from = points[index - 1]
        val to = points[index]
        val middle = (from.x + to.x) / 2
        cubicTo(middle, from.y, middle, to.y, to.x, to.y)
    }
}

/** A small chart without axes. Give it a [label] when it says something the text beside it does not. */
@Composable
public fun Sparkline(
    values: List<Double>,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Accent,
    label: String? = null,
) {
    if (values.size < 2) return
    val color = tone.color
    val thick = Metrics.borderThick
    val thin = Metrics.border
    val dash = rem(0.25f)
    Canvas(
        modifier.fillMaxWidth().height(rem(3.5f)).clearAndSetSemantics {
            if (label != null) contentDescription = label
        },
    ) {
        val low = values.min()
        val span = values.max() - low
        val inset = thick.toPx()
        val points =
            values.mapIndexed { index, value ->
                val share = if (span == 0.0) 0.5 else (value - low) / span
                Offset(
                    index * size.width / (values.size - 1),
                    (size.height - inset - share * (size.height - 2 * inset)).toFloat(),
                )
            }
        val line = Path().apply { smoothThrough(points) }
        val area =
            Path().apply {
                smoothThrough(points)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = FILL), color.copy(alpha = 0f))))
        drawLine(
            color.copy(alpha = MIDDLE_ALPHA),
            Offset(0f, size.height / 2),
            Offset(size.width, size.height / 2),
            thin.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), dash.toPx())),
        )
        drawPath(line, color, style = Stroke(thick.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
