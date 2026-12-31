package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The icon of a tone and the word a screen reader says for it. */
private const val TONE_BORDER = 0.75f

@Composable
internal fun toneIcon(tone: Tone): Pair<ImageVector, String> {
    val labels = RuiTheme.labels
    return when (tone) {
        Tone.Success -> RuiIcons.CircleCheck to labels.success
        Tone.Warning -> RuiIcons.TriangleAlert to labels.warning
        Tone.Error -> RuiIcons.CircleAlert to labels.error
        else -> RuiIcons.Info to labels.info
    }
}

/** A message in the page that needs attention. [actions] sit under the text. */
@Composable
public fun Alert(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    tone: Tone = Tone.Info,
    onDismiss: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val (icon, word) = toneIcon(tone)
    val urgent = tone == Tone.Error || tone == Tone.Warning
    val colors = RuiTheme.colors
    val plain = tone == Tone.Info || tone == Tone.Neutral
    Row(
        modifier
            .fillMaxWidth()
            .semantics { liveRegion = if (urgent) LiveRegionMode.Assertive else LiveRegionMode.Polite }
            .surface(
                Radius.lg,
                if (plain) colors.surface else tone.tint,
                if (plain) colors.border else tone.color.copy(alpha = TONE_BORDER),
            ).padding(rem(1f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            icon,
            Modifier.padding(top = rem(0.125f)).size(rem(1.25f)),
            word,
            if (plain) colors.accent else tone.color,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(rem(0.25f))) {
            Label(title, style = RuiTheme.typography.base, weight = FontWeight.Medium)
            if (description != null) Label(description, style = RuiTheme.typography.sm, color = colors.mutedForeground)
            if (actions != null) Row(horizontalArrangement = Arrangement.spacedBy(rem(0.5f)), content = actions)
        }
        if (onDismiss != null) IconButton(RuiIcons.X, RuiTheme.labels.close, onDismiss, size = ControlSize.Sm)
    }
}

/** A short line under something, such as "Saved". The icon says the tone besides the colour. */
@Composable
public fun Message(
    text: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Neutral,
) {
    val (icon, word) = toneIcon(tone)
    val color = tone.color
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(rem(0.375f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tone != Tone.Neutral) Icon(icon, label = word, tint = color)
        Label(text, style = RuiTheme.typography.sm, color = color)
    }
}
