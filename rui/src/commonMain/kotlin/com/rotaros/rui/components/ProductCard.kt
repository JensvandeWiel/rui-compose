package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.shellColors

/** A product with its own [accent]: its mark on a [Material], then what it is and does. */
@Composable
public fun ProductCard(
    name: String,
    description: String,
    modifier: Modifier = Modifier,
    accent: Color = shellColors().accent,
    onClick: (() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    Card(modifier, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            Material(Modifier.fillMaxWidth().height(rem(8f)), accent) {
                Wordmark(Modifier.align(Alignment.BottomStart).padding(rem(1f)), name = name, accent = accent)
            }
            Heading(name, scale = HeadingScale.Md)
            Text(description, variant = TextVariant.Muted)
            actions?.invoke()
        }
    }
}
