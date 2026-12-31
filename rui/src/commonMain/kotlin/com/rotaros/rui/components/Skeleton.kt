package com.rotaros.rui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

private const val PULSE = 900
private const val FAINT = 0.5f

/** A shape where content will come. Give it the size of what it stands for; wrap them in a [SkeletonGroup]. */
@Composable
public fun Skeleton(
    modifier: Modifier = Modifier.fillMaxWidth().height(rem(1f)),
    shape: Shape = Radius.sm,
) {
    val alpha by rememberInfiniteTransition(label = "skeleton").animateFloat(
        1f,
        if (RuiTheme.motion.reduced) 1f else FAINT,
        infiniteRepeatable(tween(PULSE), RepeatMode.Reverse),
        label = "pulse",
    )
    Box(modifier.alpha(alpha).surface(shape, RuiTheme.colors.hoverTint))
}

/** The shapes of one thing that loads, said once. */
@Composable
public fun SkeletonGroup(
    modifier: Modifier = Modifier,
    label: String = RuiTheme.labels.loading,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
        content = content,
    )
}
