package com.rotaros.rui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import com.rotaros.rui.components.LocalToaster
import com.rotaros.rui.components.Toaster
import com.rotaros.rui.components.rememberToasterState
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.darkColors
import com.rotaros.rui.theme.lightColors
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.systemReducedMotion
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

/** A group of the gallery and its pages, for the native list. */
class GalleryGroup(
    val name: String,
    val pages: List<String>,
)

fun galleryGroups(): List<GalleryGroup> =
    groups.map { group -> GalleryGroup(group, pages.filter { it.group == group }.map { it.name }) }

/** One page on its own; the navigation around it is SwiftUI's. */
fun galleryPage(name: String): UIViewController =
    ComposeUIViewController {
        RuiTheme(
            colors = if (galleryIsDark()) darkColors() else lightColors(),
            reducedMotion = systemReducedMotion(),
        ) {
            val toaster = rememberToasterState()
            CompositionLocalProvider(LocalToaster provides toaster) {
                Box(Modifier.fillMaxSize().background(RuiTheme.colors.background)) {
                    // Padded inside the scroll, so the page runs under the glass of the bars.
                    val safe = WindowInsets.safeDrawing.asPaddingValues()
                    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(safe)) {
                        PageView(
                            pages.first { it.name == name },
                            Modifier.fillMaxWidth().padding(rem(1f)),
                        )
                    }
                    Toaster(toaster)
                }
            }
        }
    }

/** The gallery in its app shell, whose bottom bar rui makes iOS's own. */
fun galleryShell(onPlainList: () -> Unit): UIViewController =
    // Compose would slide the whole view up for the keyboard; the shell makes room where it is needed.
    ComposeUIViewController(configure = { onFocusBehavior = OnFocusBehavior.DoNothing }) {
        // On the window, so that iOS's own bars, sheets and lists follow the choice too.
        LaunchedEffect(themeMode) {
            UIApplication.sharedApplication.keyWindow?.overrideUserInterfaceStyle =
                when (themeMode) {
                    ThemeMode.Auto -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
                    ThemeMode.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
                    ThemeMode.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
                }
        }
        // `-page DataTable` as a launch argument opens a page.
        Gallery(NSUserDefaults.standardUserDefaults.stringForKey("page") ?: "Button", onPlainList)
    }
