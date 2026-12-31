package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.theme.rem

internal actual val hasNativeTabBar: Boolean = false

@Composable
internal actual fun NativeTabBar(
    tabs: List<NativeTab>,
    modifier: Modifier,
): Unit = Unit

@Composable
internal actual fun nativeTabBarHeight(): Dp = rem(0f)

internal actual val tuckTopBar: Boolean = false
