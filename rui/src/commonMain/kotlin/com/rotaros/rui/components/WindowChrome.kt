package com.rotaros.rui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

/**
 * What a window puts around an app. A decorated desktop window makes [topBar] its title bar; elsewhere there is
 * no chrome and the bar is an ordinary row.
 */
public interface WindowChrome {
    @Composable
    public fun TopBar(content: @Composable RowScope.() -> Unit)
}

public val LocalWindowChrome: androidx.compose.runtime.ProvidableCompositionLocal<WindowChrome?> =
    compositionLocalOf { null }
