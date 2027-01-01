package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalContentColor
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class TextVariant { Body, Lead, Large, Small, Muted, Quote, Code }

/** A step of the running text, for [TextVariant.Body]. */
public enum class TextScale { Sm, Md, Lg }

/**
 * A paragraph, or another kind of running text. [Tone.Neutral] keeps the colour of the variant; say another tone
 * in the words too, not in colour alone. Text past [maxLines] ends in an ellipsis.
 */
@Composable
public fun Text(
    text: String,
    modifier: Modifier = Modifier,
    variant: TextVariant = TextVariant.Body,
    scale: TextScale = TextScale.Md,
    tone: Tone = Tone.Neutral,
    maxLines: Int = Int.MAX_VALUE,
) {
    val type = RuiTheme.typography
    val toned = toneText(tone)
    val muted = toned.takeOrElse { RuiTheme.colors.mutedForeground }
    when (variant) {
        TextVariant.Body -> {
            val style =
                if (scale == TextScale.Sm) {
                    type.sm
                } else if (scale == TextScale.Lg) {
                    type.md
                } else {
                    type.base
                }
            Label(text, modifier, style, toned, maxLines = maxLines)
        }
        TextVariant.Lead -> Label(text, modifier, type.lg, muted, maxLines = maxLines)
        TextVariant.Large -> Label(text, modifier, type.md, toned, FontWeight.SemiBold, maxLines = maxLines)
        TextVariant.Small -> Label(text, modifier, type.sm, toned, FontWeight.Medium, maxLines = maxLines)
        TextVariant.Muted -> Label(text, modifier, type.sm, muted, maxLines = maxLines)
        TextVariant.Quote -> Quote(text, modifier, toned, maxLines)
        TextVariant.Code ->
            Label(
                text,
                modifier
                    .surface(Radius.sm, LocalContentColor.current.copy(alpha = 0.08f))
                    .padding(horizontal = rem(0.3f), vertical = rem(0.125f)),
                type.sm.copy(fontFamily = type.mono),
                toned,
                maxLines = maxLines,
            )
    }
}

/** Unspecified for [Tone.Neutral]. The warning colour is too light for text on its own. */
@Composable
private fun toneText(tone: Tone): Color =
    when (tone) {
        Tone.Neutral -> Color.Unspecified
        Tone.Warning -> lerp(tone.color, RuiTheme.colors.foreground, WARNING_MIX)
        else -> tone.color
    }

private const val WARNING_MIX = 0.25f

@Composable
private fun Quote(
    text: String,
    modifier: Modifier,
    color: Color,
    maxLines: Int,
) {
    val line = RuiTheme.colors.borderStrong
    val width = Metrics.borderThick
    Label(
        text,
        modifier
            .drawBehind {
                drawLine(line, Offset.Zero, Offset(0f, size.height), width.toPx() * 2)
            }.padding(start = rem(1.5f)),
        RuiTheme.typography.base.copy(fontStyle = FontStyle.Italic),
        color,
        maxLines = maxLines,
    )
}

/** A bulleted list, or a numbered one when [ordered]. */
@Composable
public fun TextList(
    items: List<String>,
    modifier: Modifier = Modifier,
    ordered: Boolean = false,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        items.forEachIndexed { index, item ->
            Row {
                Label(if (ordered) "${index + 1}." else "•", Modifier.width(rem(1.5f)))
                Label(item)
            }
        }
    }
}
