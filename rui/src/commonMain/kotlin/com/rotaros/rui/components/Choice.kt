package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.theme.rem

/**
 * The row of a checkbox, switch or radio: the control and its label, and under the label the hint or error.
 * [toggle] makes the whole row the target.
 */
@Composable
internal fun ChoiceRow(
    label: String,
    modifier: Modifier,
    toggle: Modifier,
    hideLabel: Boolean,
    hint: String?,
    error: String?,
    enabled: Boolean,
    controlWidth: Float = 1.25f,
    control: @Composable () -> Unit,
) {
    Column(modifier.dimmed(enabled)) {
        Row(
            toggle.semantics {
                if (hideLabel) contentDescription = label
                if (error != null) error(error)
            },
            horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            control()
            if (!hideLabel) Label(label)
        }
        if (hint != null || error != null) {
            // Under the label text, and close to it.
            Box(Modifier.pullUp(rem(0.5f)).padding(start = rem(controlWidth + 0.75f))) { FieldFooter(hint, error) }
        }
    }
}

private fun Modifier.pullUp(by: Dp): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val overlap = by.roundToPx()
        layout(placeable.width, placeable.height - overlap) { placeable.placeRelative(0, -overlap) }
    }

@Composable
internal fun choiceSource(): MutableInteractionSource = androidx.compose.runtime.remember { MutableInteractionSource() }

/** The hint or error under a group of choices. */
@Composable
internal fun GroupFooter(
    hint: String?,
    error: String?,
) {
    if (hint != null || error != null) {
        Box(Modifier.padding(top = rem(0.25f))) { FieldFooter(hint, error) }
    }
}
