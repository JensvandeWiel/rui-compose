package com.rotaros.rui.components

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

/** The controller that can present: the last one presented that is not on its way out. */
internal fun topController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (true) {
        val next = top?.presentedViewController
        if (next == null || next.isBeingDismissed()) return top
        top = next
    }
}
