package com.rotaros.rui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.syntax.DiffKind
import com.rotaros.rui.syntax.DiffLine
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.withNumber
import androidx.compose.foundation.layout.Column as Stack

/** A line that stayed or a whole change, as indexes into the diff. */
private data class Chunk(
    val first: Int,
    val end: Int,
    val changed: Boolean,
)

/**
 * What was removed and added, line by line, with a sign before each so colour is not the only mark. [colour] gives
 * the syntax colours of all lines of one of the two texts. With [onRevert] each change has a button floating over
 * it that takes it back, at the side in view and not at the end of a line. With [collapse] long runs of unchanged
 * lines fold into a button that opens them.
 */
@Composable
internal fun DiffView(
    diff: List<DiffLine>,
    colour: (List<String>) -> List<AnnotatedString>,
    modifier: Modifier = Modifier,
    onRevert: ((first: Int) -> Unit)? = null,
    collapse: Boolean = false,
    viewport: Dp = Dp.Unspecified,
) {
    val labels = RuiTheme.labels.log
    val text = remember(diff, colour) { colouredLines(diff, colour) }
    val chunks = remember(diff) { chunksOf(diff) }
    val folds = remember(diff, collapse) { if (collapse) foldsOf(diff) else emptyMap() }
    var opened by remember(diff) { mutableStateOf(emptySet<Int>()) }
    Stack(modifier.fillMaxWidth()) {
        var hiddenUntil = 0
        for (chunk in chunks) {
            val end = folds[chunk.first]?.takeUnless { chunk.first in opened }
            if (end != null) {
                hiddenUntil = end
                Unchanged(end - chunk.first) { opened = opened + chunk.first }
            }
            if (chunk.first < hiddenUntil) continue
            // Above the lines after it, as the button is taller than a change of one line.
            Box(Modifier.zIndex(if (chunk.changed) 1f else 0f)) {
                Stack {
                    for (index in chunk.first until chunk.end) DiffRow(diff, index, text[index], onRevert != null)
                }
                if (chunk.changed && onRevert != null) {
                    Box(
                        Modifier.width(viewport).padding(horizontal = rem(0.5f)).align(Alignment.TopStart),
                        Alignment.TopEnd,
                    ) {
                        Button(
                            labels.revert,
                            { onRevert(chunk.first) },
                            variant = ButtonVariant.Outline,
                            size = ControlSize.Sm,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiffRow(
    diff: List<DiffLine>,
    index: Int,
    text: AnnotatedString,
    oneLine: Boolean,
) {
    val colors = RuiTheme.colors
    val labels = RuiTheme.labels.log
    val typography = RuiTheme.typography
    val line = diff[index]
    val (sign, tint, word) =
        when (line.kind) {
            DiffKind.Same -> Triple(" ", Color.Transparent, "")
            DiffKind.Added -> Triple("+", colors.successTint, labels.added)
            DiffKind.Removed -> Triple("−", colors.errorTint, labels.removed)
        }
    val number =
        line.number
            ?.toString()
            .orEmpty()
            .padStart(diff.size.toString().length)
    Label(
        buildAnnotatedString {
            append("$number $sign ")
            append(text)
        },
        Modifier
            .fillMaxWidth()
            .surface(RectangleShape, tint)
            .padding(horizontal = rem(0.75f))
            .semantics(mergeDescendants = true) {
                if (word.isNotEmpty()) contentDescription = "$word: ${line.text}"
            },
        typography.sm.copy(fontFamily = typography.mono),
        colors.foreground,
        maxLines = if (oneLine) 1 else Int.MAX_VALUE,
    )
}

@Composable
private fun Unchanged(
    lines: Int,
    onOpen: () -> Unit,
) {
    Box(Modifier.fillMaxWidth().surface(RectangleShape, RuiTheme.colors.surfaceRaised), Alignment.CenterStart) {
        Button(
            RuiTheme.labels.log.unchanged
                .withNumber(lines),
            onOpen,
            variant = ButtonVariant.Ghost,
            size = ControlSize.Sm,
        )
    }
}

/** The new and the old text are coloured each as a whole, so that a colour can run over lines. */
private fun colouredLines(
    diff: List<DiffLine>,
    colour: (List<String>) -> List<AnnotatedString>,
): List<AnnotatedString> {
    val new = colour(diff.filter { it.kind != DiffKind.Removed }.map { it.text }).iterator()
    val old = colour(diff.filter { it.kind != DiffKind.Added }.map { it.text }).iterator()
    return diff.map {
        when (it.kind) {
            DiffKind.Removed -> old.next()
            DiffKind.Added -> new.next()
            DiffKind.Same -> new.next().also { old.next() }
        }
    }
}

private fun chunksOf(diff: List<DiffLine>): List<Chunk> =
    buildList {
        var index = 0
        while (index < diff.size) {
            var end = index + 1
            val changed = diff[index].kind != DiffKind.Same
            if (changed) {
                while (end < diff.size && diff[end].kind != DiffKind.Same) end++
            }
            add(Chunk(index, end, changed))
            index = end
        }
    }

/** The button that switches the diff on and off. */
@Composable
internal fun ChangesToggle(
    shown: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        RuiTheme.labels.log.showChanges,
        onClick,
        Modifier.semantics { selected = shown },
        icon = RuiIcons.FileDiff,
        variant = if (shown) ButtonVariant.Outline else ButtonVariant.Ghost,
        size = ControlSize.Sm,
        enabled = enabled,
    )
}

/** Where each run of unchanged lines worth folding starts and ends, with some left around every change. */
private fun foldsOf(diff: List<DiffLine>): Map<Int, Int> {
    val folds = mutableMapOf<Int, Int>()
    var from = 0
    for (index in 0..diff.size) {
        if (index < diff.size && diff[index].kind == DiffKind.Same) continue
        val start = if (from == 0) 0 else from + MARGIN
        val end = if (index == diff.size) index else index - MARGIN
        if (end - start >= SMALLEST) folds[start] = end
        from = index + 1
    }
    return folds
}

private const val MARGIN = 3
private const val SMALLEST = 4
