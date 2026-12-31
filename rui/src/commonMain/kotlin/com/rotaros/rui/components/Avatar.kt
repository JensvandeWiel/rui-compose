package com.rotaros.rui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The first letters of the first and last word of a name. */
public fun initials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val picked = if (words.size > 1) listOf(words.first(), words.last()) else words
    return picked.joinToString("") { it.take(1).uppercase() }
}

/** A person as a picture, or their initials. [name] is said by screen readers, unless [decorative]. */
@Composable
public fun Avatar(
    name: String,
    modifier: Modifier = Modifier,
    image: Painter? = null,
    size: ControlSize = ControlSize.Sm,
    decorative: Boolean = false,
) {
    val colors = RuiTheme.colors
    val large = size >= ControlSize.Md
    val diameter = rem(if (large) 2.25f else 1.75f)
    Box(
        modifier
            .size(diameter)
            .clearAndSetSemantics { if (!decorative) contentDescription = name }
            .surface(Radius.full, colors.surfaceRaised, colors.borderStrong)
            .clip(Radius.full),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            val style = if (large) RuiTheme.typography.sm else RuiTheme.typography.x2s
            Label(initials(name), style = style, color = colors.foreground, weight = FontWeight.Medium)
        }
    }
}
