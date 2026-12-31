package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiAccent
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/**
 * A button. While [loading] it keeps focus and does nothing on a press. For an icon alone use the overload with
 * a `label`.
 */
@Composable
public fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant? = null,
    size: ControlSize? = null,
    radius: ButtonRadius? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    accent: androidx.compose.ui.graphics.Color? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    RuiAccent(accent) {
        ButtonBox(onClick, modifier, variant, size, radius, enabled, loading, fullWidth, null, interactionSource) {
            content()
        }
    }
}

/** A button with a word, and an icon before it. */
@Composable
public fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    variant: ButtonVariant? = null,
    size: ControlSize? = null,
    radius: ButtonRadius? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
    accent: androidx.compose.ui.graphics.Color? = null,
) {
    Button(onClick, modifier, variant, size, radius, enabled, loading, fullWidth, accent) {
        if (icon != null) Icon(icon)
        Label(text, maxLines = 1)
    }
}

/** A square button with only an icon; [label] names it for screen readers. */
@Composable
public fun IconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Ghost,
    size: ControlSize? = null,
    radius: ButtonRadius? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    ButtonBox(onClick, modifier, variant, size, radius, enabled, false, false, label, interactionSource) {
        Icon(icon)
    }
}

@Composable
private fun ButtonBox(
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant?,
    size: ControlSize?,
    radius: ButtonRadius?,
    enabled: Boolean,
    loading: Boolean,
    fullWidth: Boolean,
    iconLabel: String?,
    interactionSource: MutableInteractionSource,
    content: @Composable RowScope.() -> Unit,
) {
    val group = LocalButtonGroup.current
    val look = variant ?: group?.variant ?: ButtonVariant.Primary
    val step = size ?: group?.size ?: ControlSize.Md
    val shape = if (group != null) group.shape else (radius ?: ButtonRadius.Pill).shape()
    val works = enabled && !loading
    val hovered = interactionSource.hovered(works)
    val colors = look.colors(hovered)
    val height: Dp = Metrics.control(step)
    val padding =
        when {
            iconLabel != null -> Modifier.widthIn(min = height)
            step == ControlSize.Xs -> Modifier.padding(horizontal = rem(0.75f))
            step == ControlSize.Sm -> Modifier.padding(horizontal = rem(1f), vertical = rem(0.375f))
            else -> Modifier.padding(horizontal = rem(1.375f), vertical = rem(0.625f))
        }
    val loadingLabel = RuiTheme.labels.loading

    Row(
        modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = height)
            .control(interactionSource, shape, works, insetRing = group != null) { onClick() }
            .semantics {
                if (iconLabel != null) contentDescription = iconLabel
                if (loading) stateDescription = loadingLabel
            }.pointerHoverIcon(if (loading) PointerIcon.Default else PointerIcon.Hand)
            .dimmed(enabled)
            .alpha(if (colors.fades && hovered) HOVER_ALPHA else 1f)
            .surface(shape, fade(colors.background), colors.border)
            .then(padding),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f), Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = RuiTheme.typography.sm.copy(fontWeight = FontWeight.Medium)
        Content(fade(colors.content), style) {
            content()
            if (loading) Loading(variant = LoadingVariant.Spinner, size = ControlSize.Sm, decorative = true)
        }
    }
}
