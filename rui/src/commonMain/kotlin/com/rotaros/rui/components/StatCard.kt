package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.RuiTypography
import com.rotaros.rui.theme.rem

/** One number that matters, with what it counts. Put a [Trend] or [Sparkline] in [content]. */
@Composable
public fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    variant: CardVariant = CardVariant.Default,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val type = RuiTheme.typography
    Card(modifier, variant, onClick = onClick) {
        androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(rem(0.25f))) {
            Label(
                label.uppercase(),
                style = type.xs.copy(fontFamily = type.mono, letterSpacing = RuiTypography.caps),
                color = RuiTheme.colors.mutedForeground,
            )
            Label(
                value,
                Modifier.padding(top = rem(0.25f)),
                type.x2l.copy(letterSpacing = RuiTypography.display),
                weight = FontWeight.Medium,
            )
            content()
        }
    }
}
