package com.rotaros.rui.theme

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
public actual fun systemReducedMotion(): Boolean = UIAccessibilityIsReduceMotionEnabled()
