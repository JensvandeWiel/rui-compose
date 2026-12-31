package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The raised panel of anything that opens over the page. */
@Composable
internal fun PopupPanel(
    modifier: Modifier = Modifier,
    shape: Shape = Radius.lg,
    content: @Composable () -> Unit,
) {
    val colors = RuiTheme.colors
    Box(
        modifier
            // A higher shadow runs past what an Android popup window draws, and ends in a straight edge.
            .shadow(rem(0.5f), shape)
            .surface(shape, colors.surfaceRaised, colors.border)
            .clip(shape),
        propagateMinConstraints = true,
    ) {
        Content(colors.foreground, RuiTheme.typography.sm, content)
    }
}
