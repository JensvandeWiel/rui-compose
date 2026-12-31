package com.rotaros.rui.window

import androidx.compose.ui.window.WindowState
import com.rotaros.rui.components.Notifications
import com.rotaros.rui.components.Tone
import java.awt.Color
import java.awt.Image
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage

private const val ICON_SIZE = 32
private const val FALLBACK_COLOUR = 0x5A8F7B

/**
 * Sends a desktop notification while the window is minimized. The system wants a tray icon for that, so one is there
 * from the first notification until [remove]; a click on it brings the window back.
 */
internal class TrayNotifications(
    private val state: WindowState,
    private val title: String,
    private val image: Image?,
) : Notifications {
    private var icon: TrayIcon? = null

    override val away: Boolean
        get() = state.isMinimized

    override fun notify(
        title: String,
        message: String?,
        tone: Tone,
    ) {
        val type =
            when (tone) {
                Tone.Error -> TrayIcon.MessageType.ERROR
                Tone.Warning -> TrayIcon.MessageType.WARNING
                else -> TrayIcon.MessageType.INFO
            }
        show()?.displayMessage(title, message.orEmpty(), type)
    }

    private fun show(): TrayIcon? {
        icon?.let { return it }
        if (!SystemTray.isSupported()) return null
        val added = TrayIcon(image ?: square(), title)
        added.isImageAutoSize = true
        added.addActionListener { state.isMinimized = false }
        SystemTray.getSystemTray().add(added)
        icon = added
        return added
    }

    fun remove() {
        icon?.let { SystemTray.getSystemTray().remove(it) }
        icon = null
    }

    /** For a window without an icon: the system shows none at all for an empty one. */
    private fun square(): Image {
        val image = BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        graphics.color = Color(FALLBACK_COLOUR)
        graphics.fillRect(0, 0, ICON_SIZE, ICON_SIZE)
        graphics.dispose()
        return image
    }
}
