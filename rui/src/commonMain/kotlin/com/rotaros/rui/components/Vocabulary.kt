package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme

/** What something says. The colour is never the only signal. */
public enum class Tone { Neutral, Accent, Info, Success, Warning, Error }

/** The colour of a tone as text or icon. */
public val Tone.color: Color
    @Composable @ReadOnlyComposable
    get() =
        when (this) {
            Tone.Neutral -> RuiTheme.colors.mutedForeground
            Tone.Accent, Tone.Info -> RuiTheme.colors.accent
            Tone.Success -> RuiTheme.colors.success
            Tone.Warning -> RuiTheme.colors.warning
            Tone.Error -> RuiTheme.colors.error
        }

/** The background of a message in this tone. */
public val Tone.tint: Color
    @Composable @ReadOnlyComposable
    get() =
        when (this) {
            Tone.Neutral -> RuiTheme.colors.surface
            Tone.Accent, Tone.Info -> RuiTheme.colors.accent.copy(alpha = RuiColors.TINT_HOVER)
            Tone.Success -> RuiTheme.colors.successTint
            Tone.Warning -> RuiTheme.colors.warningTint
            Tone.Error -> RuiTheme.colors.errorTint
        }
