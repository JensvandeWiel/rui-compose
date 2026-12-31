package com.rotaros.rui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import androidx.compose.foundation.layout.Column as Stack

public enum class ChartType { Bar, Line, Area }

public class ChartSeries(
    public val label: String,
    public val values: List<Double>,
)

private const val DRAW = 600

/**
 * Numbers over [categories], as bars, lines or areas. It draws itself in. Point at or tap a category for its
 * numbers; screen readers get them all as text.
 */
@Composable
public fun Chart(
    categories: List<String>,
    series: List<ChartSeries>,
    label: String,
    modifier: Modifier = Modifier,
    type: ChartType = ChartType.Bar,
    stacked: Boolean = false,
    format: (Double) -> String = ::plainNumber,
) {
    var pointed by remember { mutableStateOf<Int?>(null) }
    val drawn = remember { Animatable(0f) }
    val spec = RuiTheme.motion.spec<Float>(if (RuiTheme.motion.reduced) 0 else DRAW)
    LaunchedEffect(Unit) { drawn.animateTo(1f, spec) }
    val colors = RuiTheme.colors.chart
    val table =
        categories.mapIndexed { index, category ->
            category + ": " + series.joinToString { "${it.label} ${format(it.values.getOrElse(index) { 0.0 })}" }
        }
    Stack(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.75f))) {
        if (series.size > 1) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(rem(1f))) {
                series.forEachIndexed { index, one ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(rem(0.375f)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Swatch(index, colors)
                        Label(one.label, style = RuiTheme.typography.xs)
                    }
                }
            }
        }
        ChartPlot(
            categories,
            series,
            type,
            stacked,
            drawn.value,
            pointed,
            { pointed = it },
            format,
            Modifier.clearAndSetSemantics { contentDescription = "$label. ${table.joinToString(". ")}" },
        )
        // The numbers of the pointed category, under the plot so they never cover it.
        Label(
            pointed?.let { table.getOrNull(it) } ?: " ",
            style = RuiTheme.typography.xs,
            color = RuiTheme.colors.mutedForeground,
        )
    }
}

@Composable
private fun Swatch(
    index: Int,
    colors: List<androidx.compose.ui.graphics.Color>,
) {
    androidx.compose.foundation.layout.Box(
        Modifier.size(rem(0.75f)).surface(Radius.sm, colors[index % colors.size]),
    )
}
