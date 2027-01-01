package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val MARKER = 1.75f

public data class Step(
    val title: String,
    val description: String? = null,
    val error: Boolean = false,
    val loading: Boolean = false,
)

/** Where you are in a few steps. Steps before [current] are done. */
@Composable
public fun Stepper(
    steps: List<Step>,
    current: Int,
    label: String,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
) {
    val box = modifier.semantics { contentDescription = label }
    if (orientation == Orientation.Vertical) {
        Column(box, verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            steps.forEachIndexed { index, step -> StepRow(step, index, current) }
        }
    } else {
        Row(box.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(rem(0.5f))) {
            steps.forEachIndexed { index, step ->
                if (index == steps.lastIndex) {
                    StepRow(step, index, current)
                } else {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(rem(0.5f))) {
                        StepRow(step, index, current)
                        Connector(index < current, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Connector(
    done: Boolean,
    modifier: Modifier,
) {
    val color = if (done) RuiTheme.colors.accent else RuiTheme.colors.border
    // In the middle of the circle beside it.
    Box(modifier.padding(top = rem(MARKER / 2)).height(Metrics.border).background(color))
}

@Composable
private fun StepRow(
    step: Step,
    index: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    val colors = RuiTheme.colors
    val labels = RuiTheme.labels
    val done = index < current
    val state =
        when {
            step.error -> labels.error
            step.loading -> labels.loading
            done -> labels.done
            index == current -> labels.current
            else -> labels.upcoming
        }
    Row(
        modifier.semantics(mergeDescendants = true) { stateDescription = state },
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.Top,
    ) {
        val accent = if (step.error) colors.error else colors.accent
        val filled = done || index == current
        Box(
            Modifier
                .size(rem(MARKER))
                .surface(
                    Radius.full,
                    if (done && !step.error) accent else colors.surfaceRaised,
                    if (filled || step.error) accent else colors.borderStrong,
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                step.loading -> Loading(variant = LoadingVariant.Spinner, size = ControlSize.Sm, decorative = true)
                step.error -> Icon(RuiIcons.X, tint = colors.error)
                done -> Icon(RuiIcons.Check, tint = colors.accentForeground)
                else -> Label("${index + 1}", style = RuiTheme.typography.sm)
            }
        }
        Column {
            val weight = if (index == current) FontWeight.SemiBold else FontWeight.Medium
            // As high as the circle, so the title is on its middle and a description goes under it.
            Box(Modifier.heightIn(min = rem(MARKER)), contentAlignment = Alignment.CenterStart) {
                Label(step.title, style = RuiTheme.typography.sm, weight = weight)
            }
            step.description?.let { Label(it, style = RuiTheme.typography.xs, color = colors.mutedForeground) }
        }
    }
}
