package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/**
 * A small count or word in a pill. Say what the colour means in [text] or in [label], which screen readers read
 * instead of the text.
 */
@Composable
public fun Badge(
    text: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Neutral,
    label: String? = null,
) {
    val colors = RuiTheme.colors
    val (background, content) =
        when (tone) {
            Tone.Neutral -> colors.hoverTint to colors.foreground
            Tone.Accent, Tone.Info -> colors.accent to colors.accentForeground
            Tone.Success -> colors.success to colors.surfaceRaised
            Tone.Warning -> colors.warning to colors.warningForeground
            Tone.Error -> colors.error to colors.surfaceRaised
        }
    val semantics =
        if (label == null) Modifier else Modifier.clearAndSetSemantics { contentDescription = label }
    Box(
        modifier
            .then(semantics)
            .widthIn(min = rem(1.5f))
            .heightIn(min = rem(1.375f))
            .surface(Radius.full, background)
            .padding(horizontal = rem(0.5f)),
        contentAlignment = Alignment.Center,
    ) {
        Label(
            text,
            style = RuiTheme.typography.xs.copy(lineHeight = (20f / 12f).em),
            color = content,
            weight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
