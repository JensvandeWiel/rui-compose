package com.rotaros.rui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import platform.UIKit.UIColor
import platform.UIKit.UITabBar
import platform.UIKit.UITabBarDelegateProtocol
import platform.UIKit.UITabBarItem
import platform.UIKit.UIUserInterfaceStyle
import platform.darwin.NSObject

// The height of a UIKit tab bar above the home indicator.
private const val BAR = 3.0625f

internal actual val hasNativeTabBar: Boolean = true

@Composable
internal actual fun nativeTabBarHeight(): Dp =
    rem(BAR) + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun NativeTabBar(
    tabs: List<NativeTab>,
    modifier: Modifier,
) {
    val images = tabs.map { rememberTabImage(it.icon) }
    val delegate = remember { TabDelegate() }
    delegate.tabs = tabs.toList()
    val labels = tabs.map { it.label }
    val selected = tabs.indexOfFirst { it.current }
    val dark = RuiTheme.colors.isDark
    val tint = RuiTheme.colors.foreground.toUIColor()
    UIKitView(
        factory = { UITabBar().also { it.delegate = delegate } },
        modifier = modifier.height(nativeTabBarHeight()),
        update = { bar ->
            bar.overrideUserInterfaceStyle = interfaceStyle(dark)
            bar.tintColor = tint
            if (bar.items.orEmpty().map { (it as UITabBarItem).title } != labels) {
                val items = labels.mapIndexed { index, label -> UITabBarItem(label, images[index], index.toLong()) }
                bar.setItems(items, animated = false)
            }
            bar.selectedItem = bar.items?.getOrNull(selected) as UITabBarItem?
        },
        // Over the Compose canvas, so that the glass has the page to show through.
        properties = UIKitInteropProperties(placedAsOverlay = true, isNativeAccessibilityEnabled = true),
    )
}

internal fun Color.toUIColor(): UIColor =
    convert(ColorSpaces.Srgb).let {
        UIColor(
            red = it.red.toDouble(),
            green = it.green.toDouble(),
            blue = it.blue.toDouble(),
            alpha = it.alpha.toDouble(),
        )
    }

internal fun interfaceStyle(dark: Boolean): UIUserInterfaceStyle =
    if (dark) UIUserInterfaceStyle.UIUserInterfaceStyleDark else UIUserInterfaceStyle.UIUserInterfaceStyleLight

private class TabDelegate :
    NSObject(),
    UITabBarDelegateProtocol {
    var tabs: List<NativeTab> = emptyList()

    override fun tabBar(
        tabBar: UITabBar,
        didSelectItem: UITabBarItem,
    ) {
        tabs.getOrNull(didSelectItem.tag.toInt())?.onClick?.invoke()
    }
}

internal actual val tuckTopBar: Boolean = true
