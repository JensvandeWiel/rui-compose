package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A person: picture, name, and a line under it. */
@Composable
public fun UserCard(
    name: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    image: Painter? = null,
) {
    Row(
        modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name, image = image, decorative = true)
        Column {
            Label(name, style = RuiTheme.typography.sm, weight = FontWeight.Medium, maxLines = 1)
            if (description != null) {
                Label(
                    description,
                    style = RuiTheme.typography.xs,
                    color = RuiTheme.colors.mutedForeground,
                    maxLines = 1,
                )
            }
        }
    }
}
