package com.rotaros.rui.components

import androidx.compose.runtime.Composable

/** Colours the icons of the system bars for what an [AppShell] draws behind them. */
@Composable
internal expect fun SystemBarIcons(onDark: Boolean)
