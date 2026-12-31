package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class TrendDirection { Up, Down, Flat }

/**
 * How a number changed, such as "12% since last week". [tone] says whether that is good or bad, which the arrow
 * does not: up is bad for a number of errors.
 */
@Composable
public fun Trend(
    text: String,
    direction: TrendDirection,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Neutral,
) {
    val labels = RuiTheme.labels
    val (icon, said) =
        when (direction) {
            TrendDirection.Up -> RuiIcons.ArrowUp to labels.up
            TrendDirection.Down -> RuiIcons.ArrowDown to labels.down
            TrendDirection.Flat -> RuiIcons.ArrowRight to labels.unchanged
        }
    val judged =
        when (tone) {
            Tone.Success -> ", ${labels.goodTrend}"
            Tone.Error -> ", ${labels.badTrend}"
            else -> ""
        }
    Row(
        modifier.clearAndSetSemantics { contentDescription = "$said$judged: $text" },
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, tint = tone.color)
        Label(text, style = RuiTheme.typography.sm, color = tone.color, weight = FontWeight.Medium)
    }
}
