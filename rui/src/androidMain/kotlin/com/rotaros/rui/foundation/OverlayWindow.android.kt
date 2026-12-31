package com.rotaros.rui.foundation

import android.graphics.Color
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

// A popup window stops above the navigation bar, which leaves a gap under a drawer. A dialog can cover the screen.
@Composable
internal actual fun OverlayWindow(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            // The overlay dims and fades by itself.
            window.setDimAmount(0f)
            window.setWindowAnimations(0)
            // Without these a dialog window paints the system bars black.
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            // Android 15 and later ignore the colours; older versions need them.
            @Suppress("DEPRECATION")
            run {
                window.statusBarColor = Color.TRANSPARENT
                window.navigationBarColor = Color.TRANSPARENT
            }
            // The status bar is over the dimmed backdrop.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
        content()
    }
}
