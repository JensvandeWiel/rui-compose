package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

public class Toast internal constructor(
    internal val id: Int,
    public val title: String,
    public val description: String?,
    public val tone: Tone,
    public val actionLabel: String?,
    public val onAction: () -> Unit,
    /** 0 stays until closed. */
    public val millis: Long,
)

private const val DEFAULT_MILLIS = 5000L

/** The messages a [Toaster] shows. */
public class ToasterState {
    internal val toasts = mutableStateListOf<Toast>()
    private var next = 0

    /** Set by the `Toaster`, so that a message sent while the app is out of sight reaches the user. */
    internal var notifications: Notifications? = null

    /** Shows a message. A warning or error stays until closed, as does one with an action. */
    public fun show(
        title: String,
        description: String? = null,
        tone: Tone = Tone.Neutral,
        actionLabel: String? = null,
        millis: Long =
            if (actionLabel != null || tone == Tone.Error || tone == Tone.Warning) 0L else DEFAULT_MILLIS,
        onAction: () -> Unit = {},
    ): Toast {
        val toast = Toast(next++, title, description, tone, actionLabel, onAction, millis)
        toasts += toast
        notifications?.takeIf { it.away }?.notify(title, description, tone)
        return toast
    }

    public fun dismiss(toast: Toast) {
        toasts -= toast
    }
}

public val LocalToaster: androidx.compose.runtime.ProvidableCompositionLocal<ToasterState> =
    staticCompositionLocalOf { ToasterState() }

@Composable
public fun rememberToasterState(): ToasterState = remember { ToasterState() }
