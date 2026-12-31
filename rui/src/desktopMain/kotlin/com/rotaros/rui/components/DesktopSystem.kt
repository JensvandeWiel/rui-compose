package com.rotaros.rui.components

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

/** One entry of a system menu. Entries with the same [section] stand together, under [heading] if it has one. */
public class DesktopMenuItem(
    public val label: String,
    public val enabled: Boolean,
    public val danger: Boolean,
    public val checked: Boolean,
    public val section: Int,
    public val heading: String?,
)

/** Where the control of a menu stands, from the top left of what its window draws. */
public class DesktopAnchor(
    public val left: Dp,
    public val bottom: Dp,
    public val width: Dp,
)

/** A question for the system's alert. */
public class DesktopAlert(
    public val title: String,
    public val description: String,
    public val confirmLabel: String,
    public val cancelLabel: String,
    public val danger: Boolean,
)

/** The menus and alerts of the desktop, from whoever owns the window. Answers come on the UI thread. */
public interface DesktopSystem {
    /** Shows a menu under [anchor], at least as wide as it. */
    public fun menu(
        items: List<DesktopMenuItem>,
        anchor: DesktopAnchor,
        dark: Boolean,
        onPick: (Int) -> Unit,
    )

    public fun alert(
        alert: DesktopAlert,
        dark: Boolean,
        onAnswer: (confirmed: Boolean) -> Unit,
    )
}

/** Without one, rui draws its own menus and alerts. */
public val LocalDesktopSystem: ProvidableCompositionLocal<DesktopSystem?> =
    staticCompositionLocalOf { null }
