package com.rotaros.rui.gallery

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Light or dark: the system's choice, or the one made in the preferences. */
enum class ThemeMode { Auto, Light, Dark }

/** Shared by every screen of the gallery, so that one choice holds for all of them. */
var themeMode by mutableStateOf(ThemeMode.Auto)

@Composable
fun galleryIsDark(): Boolean =
    when (themeMode) {
        ThemeMode.Auto -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
