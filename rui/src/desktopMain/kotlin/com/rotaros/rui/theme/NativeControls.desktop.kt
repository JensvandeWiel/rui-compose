package com.rotaros.rui.theme

// On a Mac, where a window of rui brings the system's menus and alerts.
internal actual val systemControlsByDefault: Boolean = System.getProperty("os.name").startsWith("Mac")
