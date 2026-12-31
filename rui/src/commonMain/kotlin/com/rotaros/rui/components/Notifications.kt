package com.rotaros.rui.components

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/** Where a message goes when the app cannot be seen. A `RuiWindow` has one that sends desktop notifications. */
public interface Notifications {
    /** Whether the user cannot see the app. Back it with snapshot state: toasts wait while it is true. */
    public val away: Boolean

    public fun notify(
        title: String,
        message: String?,
        tone: Tone,
    )
}

public val LocalNotifications: ProvidableCompositionLocal<Notifications?> = staticCompositionLocalOf { null }
