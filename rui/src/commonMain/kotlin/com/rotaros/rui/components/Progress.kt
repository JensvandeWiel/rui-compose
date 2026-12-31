package com.rotaros.rui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val TRAVEL = 1500
private const val TRAVELLER = 0.35f
private const val STRIPES = 12

/** How far something is, from 0 to 1. Without a [value] it is busy for an unknown time. */
@Composable
public fun Progress(
    label: String,
    modifier: Modifier = Modifier,
    value: Float? = null,
    hideLabel: Boolean = false,
    tone: Tone = Tone.Accent,
    valueText: String? = value?.let { "${(it * 100).toInt()}%" },
) {
    val colors = RuiTheme.colors
    val fill = tone.color
    val grown by animateFloatAsState(value?.coerceIn(0f, 1f) ?: 0f, RuiTheme.motion.spec(), label = "progress")
    val travel by rememberInfiniteTransition(label = "travel")
        .animateFloat(-TRAVELLER, 1f, infiniteRepeatable(tween(TRAVEL, easing = LinearEasing)), label = "bar")
    val still = RuiTheme.motion.reduced
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        if (!hideLabel) {
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
                Label(label, Modifier.weight(1f), RuiTheme.typography.sm)
                valueText?.let { Label(it, style = RuiTheme.typography.sm, color = colors.mutedForeground) }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(rem(0.5f))
                .semantics {
                    contentDescription = label
                    progressBarRangeInfo =
                        value?.let { ProgressBarRangeInfo(it, 0f..1f) } ?: ProgressBarRangeInfo.Indeterminate
                }.surface(Radius.full, colors.foreground.copy(alpha = RuiColors.TINT_SELECTED))
                .clip(Radius.full)
                .drawBehind {
                    when {
                        value != null -> drawRect(fill, size = Size(size.width * grown, size.height))
                        still -> {
                            val stripe = size.width / (STRIPES * 2)
                            repeat(STRIPES) {
                                drawRect(fill, Offset(it * 2 * stripe, 0f), Size(stripe, size.height))
                            }
                        }
                        else ->
                            drawRect(fill, Offset(travel * size.width, 0f), Size(size.width * TRAVELLER, size.height))
                    }
                },
        )
    }
}
