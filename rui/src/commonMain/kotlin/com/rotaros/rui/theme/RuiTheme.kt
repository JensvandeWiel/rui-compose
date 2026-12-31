package com.rotaros.rui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.rotaros.rui.foundation.FocusVisibility
import com.rotaros.rui.foundation.LocalContentColor
import com.rotaros.rui.foundation.LocalFocusVisibility
import com.rotaros.rui.foundation.LocalTextStyle
import com.rotaros.rui.foundation.NoIndication
import com.rotaros.rui.foundation.trackFocusVisibility

private val LocalColors = staticCompositionLocalOf { lightColors() }
private val LocalTypography = staticCompositionLocalOf<RuiTypography> { error("No RuiTheme above") }
private val LocalMotion = staticCompositionLocalOf { RuiMotion(reduced = false) }
private val LocalLabels = staticCompositionLocalOf { englishLabels }
private val LocalLowGraphics = staticCompositionLocalOf { false }
private val LocalScrollbars = staticCompositionLocalOf { ScrollbarVisibility.Auto }
internal val LocalNativeControls = staticCompositionLocalOf { systemControlsByDefault }

/** `Auto` shows a scrollbar while it is of use: near the pointer, while scrolling and with keyboard focus. */
public enum class ScrollbarVisibility { Auto, Always }

public object RuiTheme {
    public val colors: RuiColors
        @Composable @ReadOnlyComposable
        get() = LocalColors.current
    public val typography: RuiTypography
        @Composable @ReadOnlyComposable
        get() = LocalTypography.current
    public val motion: RuiMotion
        @Composable @ReadOnlyComposable
        get() = LocalMotion.current
    public val labels: RuiLabels
        @Composable @ReadOnlyComposable
        get() = LocalLabels.current

    /** Whether decoration that costs drawing time is left out. */
    public val lowGraphics: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalLowGraphics.current

    /** Whether a component uses the system's control where there is one, unless it says otherwise. */
    public val nativeControls: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalNativeControls.current

    /** When a scroll area shows its scrollbar, unless it says otherwise. */
    public val scrollbars: ScrollbarVisibility
        @Composable @ReadOnlyComposable
        get() = LocalScrollbars.current
}

/**
 * The root of every rui app: colours, type, motion and words, and what keyboard focus looks like. `lowGraphics` leaves
 * out glows and grain, for a slow machine or one without a GPU.
 */
@Composable
public fun RuiTheme(
    modifier: Modifier = Modifier,
    colors: RuiColors = if (isSystemInDarkTheme()) darkColors() else lightColors(),
    reducedMotion: Boolean = systemReducedMotion(),
    labels: RuiLabels = englishLabels,
    lowGraphics: Boolean = false,
    scrollbars: ScrollbarVisibility = ScrollbarVisibility.Auto,
    nativeControls: Boolean = systemControlsByDefault,
    content: @Composable () -> Unit,
) {
    val typography = rememberTypography()
    val motion = remember(reducedMotion) { RuiMotion(reducedMotion) }
    val focus = remember { FocusVisibility() }
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides typography,
        LocalMotion provides motion,
        LocalLabels provides labels,
        LocalLowGraphics provides lowGraphics,
        LocalScrollbars provides scrollbars,
        LocalNativeControls provides nativeControls,
        LocalContentColor provides colors.foreground,
        LocalTextStyle provides typography.base,
        LocalIndication provides NoIndication,
        LocalFocusVisibility provides focus,
    ) {
        Box(modifier.trackFocusVisibility(focus), propagateMinConstraints = true) { content() }
    }
}

/** Other colours for what is inside, such as the dark frame of an app. */
@Composable
public fun RuiThemeColors(
    colors: RuiColors,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalContentColor provides colors.foreground,
        content = content,
    )
}

/** A local accent, such as one per product. */
@Composable
public fun RuiAccent(
    accent: androidx.compose.ui.graphics.Color?,
    content: @Composable () -> Unit,
) {
    if (accent == null) {
        content()
    } else {
        CompositionLocalProvider(LocalColors provides LocalColors.current.withAccent(accent), content = content)
    }
}

/** The text style in use, for code that needs it outside a `Text`. */
public val currentTextStyle: TextStyle
    @Composable @ReadOnlyComposable
    get() = LocalTextStyle.current
