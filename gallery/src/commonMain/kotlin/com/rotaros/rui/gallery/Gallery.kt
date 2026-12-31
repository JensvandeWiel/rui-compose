package com.rotaros.rui.gallery

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.components.AppShell
import com.rotaros.rui.components.IconButton
import com.rotaros.rui.components.LocalToaster
import com.rotaros.rui.components.Menu
import com.rotaros.rui.components.Option
import com.rotaros.rui.components.SidebarGroup
import com.rotaros.rui.components.SidebarItem
import com.rotaros.rui.components.SidebarToggle
import com.rotaros.rui.components.Toaster
import com.rotaros.rui.components.Wordmark
import com.rotaros.rui.components.rememberSidebarState
import com.rotaros.rui.components.rememberToasterState
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.ScrollbarVisibility
import com.rotaros.rui.theme.darkColors
import com.rotaros.rui.theme.dutchLabels
import com.rotaros.rui.theme.englishLabels
import com.rotaros.rui.theme.lightColors
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.systemReducedMotion

private const val LARGE_TEXT = 1.3f

/** The pages that have a tab on a phone. */
private val tabPages = setOf("Button", "Input", "DataTable", "Terminal")

private class Preferences {
    var large by mutableStateOf(false)
    var reducedMotion by mutableStateOf<Boolean?>(null)
    var rightToLeft by mutableStateOf(false)
    var dutch by mutableStateOf(false)
    var lowGraphics by mutableStateOf(false)
    var scrollbars by mutableStateOf(false)
    var native by mutableStateOf<Boolean?>(null)
    var page by mutableStateOf<String?>(null)
}

/** Kept outside the composition, so that a visit to the plain list loses nothing. */
private val preferences = Preferences()

/** The playground: every component with its controls and the Kotlin for them. */
@Composable
fun Gallery(
    start: String = "Button",
    /** Offered in the preferences where the app also has the plain list. */
    onPlainList: (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    // Read outside the theme below, so it is the platform's own answer: only iOS and macOS have such controls.
    val systemControls = RuiTheme.nativeControls
    val scale = if (preferences.large) LARGE_TEXT else 1f
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * scale),
        LocalLayoutDirection provides if (preferences.rightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        val dark = galleryIsDark()
        RuiTheme(
            colors = if (dark) darkColors() else lightColors(),
            reducedMotion = preferences.reducedMotion ?: systemReducedMotion(),
            labels = if (preferences.dutch) dutchLabels else englishLabels,
            lowGraphics = preferences.lowGraphics,
            scrollbars = if (preferences.scrollbars) ScrollbarVisibility.Always else ScrollbarVisibility.Auto,
            nativeControls = preferences.native ?: RuiTheme.nativeControls,
        ) {
            val toaster = rememberToasterState()
            CompositionLocalProvider(LocalToaster provides toaster) {
                Shell(start, preferences, dark, systemControls, onPlainList)
                Toaster(toaster)
            }
        }
    }
}

@Composable
private fun Shell(
    start: String,
    preferences: Preferences,
    dark: Boolean,
    systemControls: Boolean,
    onPlainList: (() -> Unit)?,
) {
    val current = preferences.page ?: start
    val sidebar = rememberSidebarState()
    val motion = RuiTheme.motion.reduced
    AppShell(
        state = sidebar,
        header = { Wordmark(name = "rui") },
        collapsedHeader = { Wordmark(name = "rui", short = true) },
        sidebar = {
            for (group in groups) {
                SidebarGroup(group) {
                    for (page in pages.filter { it.group == group }) {
                        SidebarItem(
                            page.name,
                            iconOf(group),
                            { preferences.page = page.name },
                            current = page.name == current,
                            tab = page.name in tabPages,
                        )
                    }
                }
            }
        },
        footer = { SidebarGroup { SidebarToggle() } },
        topbarEnd = {
            IconButton(
                if (dark) RuiIcons.Sun else RuiIcons.Moon,
                if (dark) "Light theme" else "Dark theme",
                { themeMode = if (dark) ThemeMode.Light else ThemeMode.Dark },
                size = ControlSize.Sm,
            )
            Menu(trigger = { IconButton(RuiIcons.Settings, "Preferences", it::toggle, size = ControlSize.Sm) }) {
                if (onPlainList != null) MenuCheckboxItem("Plain list", false, { onPlainList() })
                MenuRadioGroup(
                    ThemeMode.entries.map { Option(it, it.name) },
                    themeMode,
                    { themeMode = it },
                    "Theme",
                )
                if (systemControls) {
                    MenuCheckboxItem("Native controls", RuiTheme.nativeControls, { preferences.native = it })
                }
                MenuCheckboxItem("Large text", preferences.large, { preferences.large = it })
                MenuCheckboxItem("Reduced motion", motion, { preferences.reducedMotion = it })
                MenuCheckboxItem("Right to left", preferences.rightToLeft, { preferences.rightToLeft = it })
                MenuCheckboxItem("Low graphics", preferences.lowGraphics, { preferences.lowGraphics = it })
                MenuCheckboxItem("Always show scrollbars", preferences.scrollbars, { preferences.scrollbars = it })
                MenuRadioGroup(
                    listOf(Option(false, "English"), Option(true, "Nederlands")),
                    preferences.dutch,
                    { preferences.dutch = it },
                    "Language of the components",
                )
            }
        },
    ) {
        val page = pages.firstOrNull { it.name == current } ?: pages.first()
        key(page.name) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PageView(page, Modifier.widthIn(max = rem(48f)).fillMaxWidth())
            }
        }
    }
}

private fun iconOf(group: String) =
    when (group) {
        "Actions" -> RuiIcons.Square
        "Content" -> RuiIcons.FileText
        "Forms" -> RuiIcons.SquareCheck
        "Dates" -> RuiIcons.Calendar
        "Data" -> RuiIcons.Table2
        "Navigation" -> RuiIcons.List
        "Overlays" -> RuiIcons.Copy
        "Feedback" -> RuiIcons.Info
        else -> RuiIcons.Lightbulb
    }
