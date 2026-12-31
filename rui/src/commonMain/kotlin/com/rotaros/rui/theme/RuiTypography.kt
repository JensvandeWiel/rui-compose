package com.rotaros.rui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.rotaros.rui.resources.Res
import com.rotaros.rui.resources.fragment_mono
import com.rotaros.rui.resources.inter_bold
import com.rotaros.rui.resources.inter_italic
import com.rotaros.rui.resources.inter_light
import com.rotaros.rui.resources.inter_medium
import com.rotaros.rui.resources.inter_regular
import com.rotaros.rui.resources.inter_semibold
import org.jetbrains.compose.resources.Font

/** The type scale. Sizes are in `sp`, so they follow the user's font size. */
@Immutable
public class RuiTypography(
    public val sans: FontFamily,
    public val mono: FontFamily,
) {
    // As in CSS, the line height also counts above the first and below the last line.
    private val leading = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

    private fun style(
        size: Float,
        line: Float,
    ) = TextStyle(fontFamily = sans, fontSize = size.sp, lineHeight = line.sp, lineHeightStyle = leading)

    public val x2s: TextStyle = style(11f, 16f)
    public val xs: TextStyle = style(12f, 16f)
    public val sm: TextStyle = style(14f, 20f)
    public val base: TextStyle = style(16f, 24f)
    public val md: TextStyle = style(18f, 24f)
    public val lg: TextStyle = style(20f, 28f)
    public val xl: TextStyle = style(24f, 28f)
    public val x2l: TextStyle = style(30f, 34f)
    public val x3l: TextStyle = style(48f, 52f)
    public val x4l: TextStyle = style(56f, 60f)
    public val x5l: TextStyle = style(80f, 84f)

    public companion object {
        public val tight: androidx.compose.ui.unit.TextUnit = (-0.02f).em
        public val display: androidx.compose.ui.unit.TextUnit = (-0.035f).em
        public val caps: androidx.compose.ui.unit.TextUnit = 0.08f.em
    }
}

@Composable
internal fun rememberTypography(): RuiTypography {
    val sans =
        FontFamily(
            Font(Res.font.inter_light, FontWeight.Light),
            Font(Res.font.inter_regular, FontWeight.Normal),
            Font(Res.font.inter_medium, FontWeight.Medium),
            Font(Res.font.inter_semibold, FontWeight.SemiBold),
            Font(Res.font.inter_bold, FontWeight.Bold),
            Font(Res.font.inter_italic, FontWeight.Normal, FontStyle.Italic),
        )
    val mono = FontFamily(Font(Res.font.fragment_mono))
    return remember(sans, mono) { RuiTypography(sans, mono) }
}
