package com.rotaros.rui.window

import com.rotaros.rui.components.DesktopAlert
import com.rotaros.rui.components.DesktopAnchor
import com.rotaros.rui.components.DesktopMenuItem
import com.rotaros.rui.components.DesktopSystem
import com.sun.jna.Callback
import com.sun.jna.Memory
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import java.awt.GraphicsEnvironment
import java.util.concurrent.ConcurrentLinkedQueue
import javax.swing.RootPaneContainer
import javax.swing.SwingUtilities

// NSAlertFirstButtonReturn.
private const val FIRST_BUTTON = 1000L

// Between a control and its menu.
private const val GAP = 4.0

/** The Objective-C runtime, as far as menus and alerts need it. */
private object ObjC {
    private val library = NativeLibrary.getInstance("objc")
    private val send = library.getFunction("objc_msgSend")

    private fun call(
        name: String,
        vararg arguments: Any?,
    ): Pointer? = library.getFunction(name).invokePointer(arguments)

    fun selector(name: String): Pointer = checkNotNull(call("sel_registerName", name))

    fun type(name: String): Pointer = checkNotNull(call("objc_getClass", name))

    fun send(
        target: Pointer,
        name: String,
        vararg arguments: Any?,
    ): Pointer? = send.invokePointer(arrayOf(target, selector(name), *arguments))

    fun make(
        target: Pointer,
        name: String,
        vararg arguments: Any?,
    ): Pointer = checkNotNull(send(target, name, *arguments))

    fun number(
        target: Pointer,
        name: String,
    ): Long = send.invokeLong(arrayOf(target, selector(name)))

    fun text(value: String): Pointer {
        val bytes = value.toByteArray()
        val memory = Memory(bytes.size + 1L)
        memory.write(0, bytes, 0, bytes.size)
        memory.setByte(bytes.size.toLong(), 0)
        return make(type("NSString"), "stringWithUTF8String:", memory)
    }

    /** An object whose `run:` and `picked:` are these. */
    fun target(
        run: Method,
        picked: Method,
    ): Pointer {
        val type = checkNotNull(call("objc_allocateClassPair", type("NSObject"), "RuiSystemTarget", 0))
        val add = library.getFunction("class_addMethod")
        add.invokeInt(arrayOf(type, selector("run:"), run, "v@:@"))
        add.invokeInt(arrayOf(type, selector("picked:"), picked, "v@:@"))
        library.getFunction("objc_registerClassPair").invokeVoid(arrayOf(type))
        return make(make(type, "alloc"), "init")
    }
}

private fun interface Method : Callback {
    fun invoke(
        self: Pointer?,
        command: Pointer?,
        argument: Pointer?,
    )
}

/**
 * NSMenu and NSAlert. AppKit takes them on its main thread only, reached through the run loop: a block on the main
 * queue would hold that queue for as long as they are open, and drawing waits on it.
 */
internal object AppKitLoop {
    private val waiting = ConcurrentLinkedQueue<() -> Unit>()
    var picked = -1

    // Held here so that the callbacks are not collected while AppKit has them.
    private val run = Method { _, _, _ -> waiting.poll()?.invoke() }
    private val pick = Method { _, _, item -> picked = ObjC.number(checkNotNull(item), "tag").toInt() }
    val target by lazy { ObjC.target(run, pick) }

    fun onMain(work: () -> Unit) {
        waiting.add(work)
        ObjC.send(target, "performSelectorOnMainThread:withObject:waitUntilDone:", ObjC.selector("run:"), null, false)
    }
}

/** The menus and alerts of one [window]. */
internal class MacSystem(
    private val window: RootPaneContainer,
) : DesktopSystem {
    private fun appearance(dark: Boolean): Pointer {
        val name = if (dark) "NSAppearanceNameDarkAqua" else "NSAppearanceNameAqua"
        return ObjC.make(ObjC.type("NSAppearance"), "appearanceNamed:", ObjC.text(name))
    }

    override fun menu(
        items: List<DesktopMenuItem>,
        anchor: DesktopAnchor,
        dark: Boolean,
        onPick: (Int) -> Unit,
    ) {
        // AWT counts down from the top of the first screen, AppKit up from its bottom.
        val origin = window.contentPane.locationOnScreen
        val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice
        val x = origin.x + anchor.left.value.toDouble()
        val y = screen.defaultConfiguration.bounds.height - origin.y - anchor.bottom.value - GAP
        AppKitLoop.onMain {
            val menu = ObjC.make(ObjC.make(ObjC.type("NSMenu"), "alloc"), "init")
            ObjC.send(menu, "setAutoenablesItems:", false)
            ObjC.send(menu, "setMinimumWidth:", anchor.width.value.toDouble())
            ObjC.send(menu, "setAppearance:", appearance(dark))
            items.forEachIndexed { index, item ->
                val before = items.getOrNull(index - 1)
                if (before != null && before.section != item.section) add(menu, separator())
                val heading = item.heading
                if (heading != null && before?.heading != heading) add(menu, header(heading))
                add(menu, entry(item, index))
            }
            AppKitLoop.picked = -1
            // Returns once the menu has closed.
            ObjC.send(menu, "popUpMenuPositioningItem:atLocation:inView:", null, x, y, null)
            ObjC.send(menu, "release")
            val chosen = AppKitLoop.picked
            if (chosen >= 0) SwingUtilities.invokeLater { onPick(chosen) }
        }
    }

    private fun add(
        menu: Pointer,
        item: Pointer,
    ) {
        ObjC.send(menu, "addItem:", item)
    }

    private fun separator() = ObjC.make(ObjC.type("NSMenuItem"), "separatorItem")

    private fun header(title: String) = ObjC.make(ObjC.type("NSMenuItem"), "sectionHeaderWithTitle:", ObjC.text(title))

    private fun entry(
        item: DesktopMenuItem,
        index: Int,
    ): Pointer {
        val empty = ObjC.text("")
        val made =
            ObjC.make(
                ObjC.make(ObjC.type("NSMenuItem"), "alloc"),
                "initWithTitle:action:keyEquivalent:",
                ObjC.text(item.label),
                ObjC.selector("picked:"),
                empty,
            )
        ObjC.send(made, "setTarget:", AppKitLoop.target)
        ObjC.send(made, "setTag:", index.toLong())
        ObjC.send(made, "setEnabled:", item.enabled)
        ObjC.send(made, "setState:", if (item.checked) 1L else 0L)
        if (item.danger) ObjC.send(made, "setAttributedTitle:", red(item.label))
        return ObjC.make(made, "autorelease")
    }

    private fun red(label: String): Pointer {
        val color = ObjC.make(ObjC.type("NSColor"), "systemRedColor")
        val attributes =
            ObjC.make(ObjC.type("NSDictionary"), "dictionaryWithObject:forKey:", color, ObjC.text("NSColor"))
        val title = ObjC.make(ObjC.type("NSAttributedString"), "alloc")
        val made = ObjC.make(title, "initWithString:attributes:", ObjC.text(label), attributes)
        return ObjC.make(made, "autorelease")
    }

    override fun alert(
        alert: DesktopAlert,
        dark: Boolean,
        onAnswer: (Boolean) -> Unit,
    ) {
        AppKitLoop.onMain {
            val made = ObjC.make(ObjC.make(ObjC.type("NSAlert"), "alloc"), "init")
            ObjC.send(made, "setMessageText:", ObjC.text(alert.title))
            ObjC.send(made, "setInformativeText:", ObjC.text(alert.description))
            val confirm = ObjC.make(made, "addButtonWithTitle:", ObjC.text(alert.confirmLabel))
            val cancel = ObjC.make(made, "addButtonWithTitle:", ObjC.text(alert.cancelLabel))
            if (alert.danger) ObjC.send(confirm, "setHasDestructiveAction:", true)
            // Escape, whatever the language of the label.
            ObjC.send(cancel, "setKeyEquivalent:", ObjC.text("\u001B"))
            ObjC.send(ObjC.make(made, "window"), "setAppearance:", appearance(dark))
            val answer = ObjC.number(made, "runModal")
            ObjC.send(made, "release")
            SwingUtilities.invokeLater { onAnswer(answer == FIRST_BUTTON) }
        }
    }
}
