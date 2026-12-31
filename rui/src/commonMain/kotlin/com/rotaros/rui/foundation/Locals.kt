package com.rotaros.rui.foundation

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** The colour of text and icons here, as CSS `currentColor`. */
public val LocalContentColor: androidx.compose.runtime.ProvidableCompositionLocal<Color> =
    compositionLocalOf { Color.Unspecified }

public val LocalTextStyle: androidx.compose.runtime.ProvidableCompositionLocal<TextStyle> =
    compositionLocalOf { TextStyle.Default }
