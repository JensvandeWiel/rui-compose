package com.rotaros.rui.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.outlineWhen
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.mix
import com.rotaros.rui.theme.rem

/**
 * The box that looks like a field. Focus turns the border accent; the outline shows only when the keyboard
 * brought focus here.
 */
@Composable
internal fun FieldBox(
    source: MutableInteractionSource,
    modifier: Modifier = Modifier,
    variant: FieldVariant = FieldVariant.Default,
    size: ControlSize = ControlSize.Md,
    enabled: Boolean = true,
    invalid: Boolean = false,
    active: Boolean = false,
    padding: Dp = rem(0.875f),
    spacing: Dp = rem(0.625f),
    content: @Composable RowScope.() -> Unit,
) {
    val focused by source.collectIsFocusedAsState()
    val visibility = LocalFocusVisibility.current
    var ring by remember { mutableStateOf(false) }
    LaunchedEffect(focused) { ring = focused && visibility.keyboard }
    val group = LocalInputGroup.current
    val wrong = invalid || group?.invalid == true
    val colors = RuiTheme.colors
    val hovered = source.hovered(enabled)
    val on = focused || active
    val ghost = variant == FieldVariant.Ghost
    val border =
        when {
            wrong -> colors.error
            on -> colors.accent
            ghost -> Color.Transparent
            hovered -> colors.foreground
            else -> colors.borderStrong
        }
    val rest = if (ghost) colors.hoverTint else colors.surfaceRaised
    val background =
        when {
            wrong -> mix(colors.error, colors.fieldTint, colors.surfaceRaised)
            on -> mix(colors.accent, colors.fieldTint, colors.surfaceRaised)
            ghost && hovered -> colors.foreground.copy(alpha = RuiColors.TINT_SELECTED)
            else -> rest
        }
    val shape = if (group != null) RectangleShape else Radius.md
    Row(
        modifier
            .hoverable(source, enabled)
            .dimmed(enabled)
            .heightIn(min = Metrics.control(size))
            .outlineWhen(ring, shape, inset = group != null)
            .surface(shape, fade(background), fade(border))
            .padding(horizontal = padding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val row = this
        val type = RuiTheme.typography
        Content(style = if (size < ControlSize.Md) type.sm else type.base) { row.content() }
    }
}
