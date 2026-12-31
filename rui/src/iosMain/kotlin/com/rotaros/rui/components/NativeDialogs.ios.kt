package com.rotaros.rui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.rotaros.rui.theme.LocalNativeControls
import com.rotaros.rui.theme.RuiTheme
import kotlinx.coroutines.delay
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleCancel
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertActionStyleDestructive
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIModalPresentationPageSheet
import platform.UIKit.UIPresentationController
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.modalInPresentation
import platform.UIKit.presentationController
import platform.UIKit.sheetPresentationController
import platform.darwin.NSObject

// Long enough for the alert to have left before it is asked for again.
private const val AGAIN = 600L

@Composable
internal actual fun NativeAlert(
    title: String,
    description: String,
    confirmLabel: String,
    cancelLabel: String,
    danger: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val confirm by rememberUpdatedState(onConfirm)
    val cancel by rememberUpdatedState(onCancel)
    var pressed by remember { mutableStateOf(0) }
    var shown by remember { mutableStateOf(0) }
    // Still asked for after a press, so it comes back.
    LaunchedEffect(pressed) {
        if (pressed == 0) return@LaunchedEffect
        delay(AGAIN)
        shown = pressed
    }
    val dark = RuiTheme.colors.isDark
    DisposableEffect(shown, title, description) {
        val alert = UIAlertController.alertControllerWithTitle(title, description, UIAlertControllerStyleAlert)
        alert.overrideUserInterfaceStyle = interfaceStyle(dark)
        alert.addAction(
            UIAlertAction.actionWithTitle(cancelLabel, UIAlertActionStyleCancel) {
                pressed++
                cancel()
            },
        )
        val style = if (danger) UIAlertActionStyleDestructive else UIAlertActionStyleDefault
        alert.addAction(
            UIAlertAction.actionWithTitle(confirmLabel, style) {
                pressed++
                confirm()
            },
        )
        topController()?.presentViewController(alert, animated = true, completion = null)
        onDispose {
            if (alert.presentingViewController != null) alert.dismissViewControllerAnimated(true, completion = null)
        }
    }
}

@Composable
internal actual fun NativeContentSheet(
    onClose: () -> Unit,
    dismissible: Boolean,
    content: @Composable () -> Unit,
) {
    val close by rememberUpdatedState(onClose)
    val shown by rememberUpdatedState(content)
    // The sheet is a composition of its own; this hands it the theme and everything else the app provided.
    val locals by rememberUpdatedState(currentCompositionLocalContext)
    val delegate = remember { SheetDismissal { close() } }
    val dark = RuiTheme.colors.isDark
    DisposableEffect(Unit) {
        val sheet =
            ComposeUIViewController {
                CompositionLocalProvider(locals) {
                    // A system view in here would be placed against the screen, so rui's own are used.
                    CompositionLocalProvider(LocalNativeControls provides false) {
                        Box(Modifier.fillMaxSize().background(RuiTheme.colors.surface)) { shown() }
                    }
                }
            }
        sheet.modalPresentationStyle = UIModalPresentationPageSheet
        sheet.overrideUserInterfaceStyle = interfaceStyle(dark)
        sheet.modalInPresentation = !dismissible
        sheet.sheetPresentationController?.let {
            it.detents =
                listOf(
                    UISheetPresentationControllerDetent.mediumDetent(),
                    UISheetPresentationControllerDetent.largeDetent(),
                )
            it.prefersGrabberVisible = true
        }
        sheet.presentationController?.delegate = delegate
        topController()?.presentViewController(sheet, animated = true, completion = null)
        onDispose {
            if (sheet.presentingViewController != null) sheet.dismissViewControllerAnimated(true, completion = null)
        }
    }
}

internal class SheetDismissal(
    private val onClose: () -> Unit,
) : NSObject(),
    UIAdaptivePresentationControllerDelegateProtocol {
    override fun presentationControllerDidDismiss(presentationController: UIPresentationController) = onClose()
}
