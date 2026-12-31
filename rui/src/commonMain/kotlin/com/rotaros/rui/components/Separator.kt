package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme

/** A thin line between parts. A vertical one takes the height of the row it is in. */
@Composable
public fun Separator(
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    color: Color = RuiTheme.colors.border,
) {
    val line =
        if (orientation == Orientation.Horizontal) {
            Modifier.fillMaxWidth().height(Metrics.border)
        } else {
            Modifier.fillMaxHeight().width(Metrics.border)
        }
    Box(modifier.then(line).background(color))
}
