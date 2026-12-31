package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.LocalContentColor
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme

public enum class LinkVariant { Default, Muted, Plain }

/** A link to another page. For an action on this page use [Button]. */
@Composable
public fun Link(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: LinkVariant = LinkVariant.Default,
) {
    val colors = RuiTheme.colors
    val source = remember { MutableInteractionSource() }
    val hovered = source.hovered()
    val content =
        when (variant) {
            LinkVariant.Default -> if (hovered) colors.accent else colors.foreground
            LinkVariant.Muted -> if (hovered) colors.foreground else colors.mutedForeground
            LinkVariant.Plain -> LocalContentColor.current
        }
    val color = fade(content)
    val line = if (variant == LinkVariant.Default) colors.accent else color
    val width = Metrics.border
    val underline =
        if (variant == LinkVariant.Plain) {
            Modifier
        } else {
            Modifier.drawBehind {
                drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), width.toPx())
            }
        }
    Label(
        text,
        modifier.control(source, Radius.sm, role = Role.Button) { onClick() }.then(underline),
        color = color,
    )
}

/** A link that opens [url] with the system. */
@Composable
public fun Link(
    text: String,
    url: String,
    modifier: Modifier = Modifier,
    variant: LinkVariant = LinkVariant.Default,
) {
    val uri = LocalUriHandler.current
    Link(text, { uri.openUri(url) }, modifier, variant)
}
