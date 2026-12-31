package com.rotaros.rui.terminal

public enum class CtrlC { CopyWhenSelected, Cancel }

/** What the keys and a paste of several lines do in a `Terminal`. */
public data class ClipboardPolicy(
    val ctrlC: CtrlC,
    /** Asks before lines that were pasted run; else they run one after another. */
    val confirmMultiLine: Boolean = true,
) {
    public companion object {
        public val Windows: ClipboardPolicy = ClipboardPolicy(CtrlC.CopyWhenSelected)
        public val Console: ClipboardPolicy = ClipboardPolicy(CtrlC.CopyWhenSelected)
        public val Unix: ClipboardPolicy = ClipboardPolicy(CtrlC.Cancel)
    }
}

/** The lines of a pasted text; a line break at the end is not a command of its own. */
public fun pastedLines(text: String): List<String> = text.removeSuffix("\n").removeSuffix("\r").split(Regex("\r?\n"))
