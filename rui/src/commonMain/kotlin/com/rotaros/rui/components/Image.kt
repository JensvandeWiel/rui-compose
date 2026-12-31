package com.rotaros.rui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme

/**
 * A picture with its description. Loading is up to the app: give no [painter] while there is none, and
 * [loading] or [failed] says which it is. An empty [description] marks a decorative picture.
 */
@Composable
public fun Image(
    painter: Painter?,
    description: String,
    modifier: Modifier = Modifier,
    scale: ContentScale = ContentScale.Crop,
    shape: Shape = Radius.lg,
    loading: Boolean = false,
    failed: Boolean = false,
) {
    Box(
        modifier
            .clearAndSetSemantics { if (description.isNotEmpty()) contentDescription = description }
            .surface(shape, RuiTheme.colors.hoverTint)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        when {
            failed -> Icon(RuiIcons.ImageOff, tint = RuiTheme.colors.mutedForeground)
            painter != null -> Image(painter, null, Modifier.fillMaxSize(), contentScale = scale)
            loading -> Skeleton(Modifier.fillMaxSize(), shape)
        }
    }
}
