package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class CardVariant { Default, Raised }

/** A bordered box. With [onClick] the whole card is one control. */
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Default,
    shape: Shape = Radius.card,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = RuiTheme.colors
    val source = remember { MutableInteractionSource() }
    val background = if (variant == CardVariant.Raised) colors.surfaceRaised else colors.surface
    val border =
        when {
            onClick == null -> colors.border
            source.hovered(enabled) -> colors.foreground
            else -> colors.borderStrong
        }
    val control = if (onClick == null) Modifier else Modifier.control(source, shape, enabled, onClick = onClick)
    Column(
        modifier
            .then(control)
            .dimmed(enabled)
            .surface(shape, background, fade(border))
            .clip(shape)
            .padding(rem(1.5f)),
        content = content,
    )
}
