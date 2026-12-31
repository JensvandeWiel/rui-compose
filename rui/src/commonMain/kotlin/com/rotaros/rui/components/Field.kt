package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public enum class FieldVariant { Default, Ghost }

/** The label over a field, the field, and its hint or what is wrong with it. */
@Composable
public fun FieldFrame(
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    content: @Composable () -> Unit,
) {
    val grouped = LocalInputGroup.current != null
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        if (!hideLabel && !grouped) FieldLabel(label)
        content()
        if (!grouped) FieldFooter(hint, error)
    }
}

@Composable
internal fun FieldLabel(label: String) {
    Label(label, style = RuiTheme.typography.sm, weight = FontWeight.Medium)
}

/** The error if there is one, else the hint. */
@Composable
internal fun FieldFooter(
    hint: String?,
    error: String?,
) {
    if (error != null) {
        Row(
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(rem(0.375f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(RuiIcons.CircleAlert, tint = RuiTheme.colors.error)
            Label(error, style = RuiTheme.typography.sm, color = RuiTheme.colors.error)
        }
    } else if (hint != null) {
        Label(hint, style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
    }
}
