package com.rotaros.rui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.rotaros.rui.theme.rem

private const val NARROW = 48f

/** Whether the window is too narrow for a sidebar beside the page, the `md` breakpoint of the React library. */
@Composable
internal fun narrowWindow(): Boolean {
    val width = LocalWindowInfo.current.containerSize.width
    return with(LocalDensity.current) { width < rem(NARROW).toPx() }
}
