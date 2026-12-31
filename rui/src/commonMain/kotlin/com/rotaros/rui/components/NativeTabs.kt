package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

/** One tab as a system's own bar takes it. */
internal class NativeTab(
    val label: String,
    val icon: ImageVector,
) {
    var current by mutableStateOf(false)
    var onClick: () -> Unit = {}
}

/** Where the items of the bottom bar go when the system draws that bar; null when rui does. */
internal val LocalNativeTabs = compositionLocalOf<MutableList<NativeTab>?> { null }

/** Whether the system has a tab bar to use in place of the one of rui. */
internal expect val hasNativeTabBar: Boolean

/** The system's own tab bar, over the bottom of the page. */
@Composable
internal expect fun NativeTabBar(
    tabs: List<NativeTab>,
    modifier: Modifier,
)

/** How much of the bottom of the page the bar covers. */
@Composable
internal expect fun nativeTabBarHeight(): Dp

/** Adds a tab to the system's bar for as long as the caller is shown. */
@Composable
internal fun NativeTabEntry(
    tabs: MutableList<NativeTab>,
    label: String,
    icon: ImageVector,
    current: Boolean,
    onClick: () -> Unit,
) {
    val tab = remember(label, icon) { NativeTab(label, icon) }
    SideEffect {
        tab.current = current
        tab.onClick = onClick
    }
    DisposableEffect(tabs, tab) {
        tabs.add(tab)
        onDispose { tabs.remove(tab) }
    }
}

internal fun nativeTabList(): MutableList<NativeTab> = mutableStateListOf()
