package com.rotaros.rui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private const val LINES = 4
private const val GROUP = 0.7f
private const val AREA = 0.2f

/** A round step for about four grid lines over [span]. */
internal fun niceStep(span: Double): Double {
    if (span <= 0) return 1.0
    val raw = span / LINES
    val power = 10.0.pow(floor(log10(raw)))
    val step = listOf(1.0, 2.0, 2.5, 5.0, 10.0).first { it * power >= raw }
    return step * power
}

@Composable
internal fun ChartPlot(
    categories: List<String>,
    series: List<ChartSeries>,
    type: ChartType,
    stacked: Boolean,
    progress: Float,
    pointed: Int?,
    onPoint: (Int?) -> Unit,
    format: (Double) -> String,
    modifier: Modifier,
) {
    val colors = RuiTheme.colors
    val measurer = rememberTextMeasurer()
    val style = RuiTheme.typography.x2s.copy(color = colors.mutedForeground)
    val gutter = rem(2.5f)
    val footer = rem(1.25f)
    val line = Metrics.border
    val thick = Metrics.borderThick
    val totals = categories.indices.map { index -> series.map { it.values.getOrElse(index) { 0.0 } } }
    val highest = totals.maxOfOrNull { if (stacked) it.filter { v -> v > 0 }.sum() else it.maxOrNull() ?: 0.0 } ?: 0.0
    val lowest = minOf(0.0, totals.minOfOrNull { it.minOrNull() ?: 0.0 } ?: 0.0)
    val step = niceStep(highest - lowest)
    val top = (ceil(highest / step) * step).coerceAtLeast(step)
    val bottom = floor(lowest / step) * step

    Canvas(
        modifier.fillMaxWidth().height(rem(14f)).pointerInput(categories.size) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val x =
                        event.changes
                            .first()
                            .position.x - gutter.toPx()
                    val at = (x / (size.width - gutter.toPx()) * categories.size).toInt()
                    when (event.type) {
                        PointerEventType.Move, PointerEventType.Press -> onPoint(at.takeIf { it in categories.indices })
                        PointerEventType.Exit -> onPoint(null)
                    }
                }
            }
        },
    ) {
        if (categories.isEmpty()) return@Canvas
        val left = gutter.toPx()
        val height = size.height - footer.toPx()
        val width = (size.width - left) / categories.size

        fun y(value: Double) = (height * (1 - (value - bottom) / (top - bottom))).toFloat()
        var tick = bottom
        while (tick <= top + step / 2) {
            drawLine(colors.border, Offset(left, y(tick)), Offset(size.width, y(tick)), line.toPx())
            val text = measurer.measure(format(tick), style)
            val above = (y(tick) - text.size.height / 2).coerceIn(0f, height)
            drawText(text, topLeft = Offset((left - text.size.width - line.toPx() * 4).coerceAtLeast(0f), above))
            tick += step
        }
        pointed?.let { drawRect(colors.hoverTint, Offset(left + it * width, 0f), Size(width, height)) }
        categories.forEachIndexed { index, category ->
            val text = measurer.measure(category, style)
            val x = left + index * width + (width - text.size.width) / 2
            drawText(text, topLeft = Offset(x, height + line.toPx() * 4))
        }
        series.forEachIndexed { number, one ->
            val color = colors.chart[number % colors.chart.size]
            if (type == ChartType.Bar) {
                val bar = width * GROUP / if (stacked) 1 else series.size
                for (index in categories.indices) {
                    val value = one.values.getOrElse(index) { 0.0 }
                    val under = if (stacked) series.take(number).sumOf { it.values.getOrElse(index) { 0.0 } } else 0.0
                    val x = left + index * width + width * (1 - GROUP) / 2 + if (stacked) 0f else number * bar
                    val zero = y(under)
                    val end = zero + (y(under + value * progress) - zero)
                    drawRoundRect(
                        color,
                        Offset(x, minOf(zero, end)),
                        Size(bar - line.toPx(), kotlin.math.abs(zero - end)),
                        CornerRadius(line.toPx() * 2),
                    )
                }
            } else {
                val points =
                    categories.indices.map { index ->
                        val value = one.values.getOrElse(index) { 0.0 }
                        Offset(left + index * width + width / 2, y(bottom + (value - bottom) * progress))
                    }
                if (type == ChartType.Area) {
                    val area = Path().apply { smoothThrough(points) }
                    area.lineTo(points.last().x, y(bottom))
                    area.lineTo(points.first().x, y(bottom))
                    drawPath(area, color.copy(alpha = AREA))
                }
                drawPath(Path().apply { smoothThrough(points) }, color, style = Stroke(thick.toPx()))
                for (point in points) drawCircle(color, thick.toPx() * 1.5f, point)
            }
        }
    }
}
