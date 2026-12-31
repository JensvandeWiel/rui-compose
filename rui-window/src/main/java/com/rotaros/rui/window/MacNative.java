package com.rotaros.rui.window;

import dev.nucleusframework.window.utils.macos.JniMacTitleBarBridge;
import java.awt.Window;

/** Nucleus keeps its bridge internal to Kotlin, which Java does not see. */
final class MacNative {
    static long window(Window window) {
        return JniMacTitleBarBridge.nativeGetNSWindowPtr(window);
    }

    static void drag(Window window) {
        JniMacTitleBarBridge.nativeStartWindowDrag(window(window));
    }

    static void doubleClick(Window window) {
        JniMacTitleBarBridge.nativePerformTitleBarDoubleClickAction(window(window));
    }

    private MacNative() {}
}
