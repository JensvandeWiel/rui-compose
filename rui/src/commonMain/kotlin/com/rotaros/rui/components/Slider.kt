package com.rotaros.rui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/**
 * A number picked by dragging, shown beside its label. The arrows move one [step], Page Up and Down ten, and Home and
 * End go to the ends. [onValueChangeFinished] is called when the thumb or the key is let go, such as to save. [end]
 * stands level with the track, such as a field to type the number in. `Sm` makes it lower. Without [showValue] the value is not written out,
 * such as beside a field that shows it.
 */
@Composable
public fun Slider(
    value: Double,
    onValueChange: (Double) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    min: Double = 0.0,
    max: Double = 100.0,
    step: Double = 1.0,
    size: ControlSize = ControlSize.Md,
    end: (@Composable () -> Unit)? = null,
    format: (Double) -> String = ::plainNumber,
    onValueChangeFinished: () -> Unit = {},
    showValue: Boolean = true,
) {
    val set = { next: Double -> if (next != value) onValueChange(next) }
    FieldFrame(label, modifier, true, hint, error) {
        Column {
            if (!hideLabel || showValue) {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(rem(0.75f)), Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { if (!hideLabel) FieldLabel(label) }
                    if (showValue) {
                        Label(format(value), style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
                    }
                }
            }
            val range = SliderRange(min, max, step)
            val height = Metrics.control(size)
            Row(
                horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    val shown = format(value)
                    SliderTrack(value, range, label, shown, height, error != null, enabled, set, onValueChangeFinished)
                }
                end?.invoke()
            }
        }
    }
}

@Composable
private fun SliderTrack(
    value: Double,
    range: SliderRange,
    label: String,
    shown: String,
    height: Dp,
    invalid: Boolean,
    enabled: Boolean,
    set: (Double) -> Unit,
    finished: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val focus = remember { FocusRequester() }
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    val colors = RuiTheme.colors
    val accent = fade(if (invalid) colors.error else colors.accent)
    val rest = colors.borderStrong
    val knob = fade(if (source.hovered(enabled)) accent else colors.surfaceRaised)
    val thumb = rem(1.25f)
    val thickness = rem(0.375f)
    val fraction = range.fraction(value)
    val input =
        if (enabled) {
            Modifier
                .sliderKeys(value, range, mirrored, set, finished)
                .focusRequester(focus)
                .focusable(interactionSource = source)
                .hoverable(source)
                .sliderPointer(range, thumb, mirrored, focus, set, finished)
        } else {
            Modifier
        }
    val semantics =
        Modifier.semantics {
            contentDescription = label
            stateDescription = shown
            progressBarRangeInfo =
                ProgressBarRangeInfo(value.toFloat(), range.min.toFloat()..range.max.toFloat(), range.steps)
            if (!enabled) disabled()
            setProgress {
                if (enabled) {
                    set(range.snap(it.toDouble()))
                    finished()
                }
                enabled
            }
        }

    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .dimmed(enabled)
            .then(semantics)
            .then(input)
            .drawBehind {
                val high = thickness.toPx()
                val half = thumb.toPx() / 2
                val top = (size.height - high) / 2
                val filled = half + (size.width - 2 * half) * fraction
                val round = CornerRadius(high / 2)
                drawRoundRect(rest, Offset(0f, top), Size(size.width, high), round)
                val left = if (mirrored) size.width - filled else 0f
                drawRoundRect(accent, Offset(left, top), Size(filled, high), round)
            },
    ) {
        Box(
            Modifier
                .align(BiasAlignment(2 * fraction - 1, 0f))
                .focusRing(source, CircleShape)
                .size(thumb)
                .surface(CircleShape, knob)
                .surface(CircleShape, border = accent),
        )
    }
}
