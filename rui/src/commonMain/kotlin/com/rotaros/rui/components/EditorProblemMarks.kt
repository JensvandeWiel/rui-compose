package com.rotaros.rui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.DiagnosticSeverity
import com.rotaros.rui.syntax.rangeOf
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlin.math.roundToInt

/** Where a problem is in the text: one box for each row that it runs over. */
internal fun boxesOf(
    diagnostic: Diagnostic,
    layout: TextLayoutResult,
): List<Rect> {
    val (from, to) = rangeOf(diagnostic, layout.layoutInput.text.text)
    return buildList {
        var at = from
        while (at < to) {
            val row = layout.getLineForOffset(at)
            val end = minOf(to, layout.getLineEnd(row, visibleEnd = true))
            if (end <= at) break
            val left = layout.getHorizontalPosition(at, usePrimaryDirection = true)
            val right = layout.getHorizontalPosition(end, usePrimaryDirection = true)
            add(Rect(left, layout.getLineTop(row), right, layout.getLineBottom(row)))
            at = layout.getLineEnd(row)
        }
    }
}

@Composable
internal fun Modifier.underlines(
    text: String,
    look: EditorLook,
    layout: TextLayoutResult?,
): Modifier {
    val colors = RuiTheme.colors
    val line = rem(0.09375f)
    val wave = rem(0.1875f)
    return drawBehind {
        val result = layout ?: return@drawBehind
        if (result.layoutInput.text.text != text) return@drawBehind
        for (diagnostic in look.diagnostics) {
            val colour = diagnostic.severity.colour(colors)
            for (box in boxesOf(diagnostic, result)) {
                val y = box.bottom - line.toPx()
                if (look.underline == ProblemUnderline.Straight) {
                    drawLine(colour, Offset(box.left, y), Offset(box.right, y), line.toPx())
                } else {
                    drawPath(wavy(box.left, box.right, y, wave.toPx()), colour, style = Stroke(line.toPx()))
                }
            }
        }
    }
}

private fun wavy(
    left: Float,
    right: Float,
    y: Float,
    size: Float,
): Path =
    Path().apply {
        moveTo(left, y)
        var x = left
        var up = true
        while (x < right) {
            quadraticTo(x + size / 2, if (up) y - size else y + size, x + size, y)
            x += size
            up = !up
        }
    }

/** Tells where the pointer is over the text, without taking anything from the field. */
internal fun Modifier.pointed(onPoint: (Offset?) -> Unit): Modifier =
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val at =
                    event.changes
                        .first()
                        .position
                        .takeUnless { event.type == PointerEventType.Exit || event.type == PointerEventType.Press }
                onPoint(at)
            }
        }
    }

/**
 * What is wrong under the pointer, tinted by how bad it is. The list under the text says the same, for those
 * without a pointer. [inset] is the room between the edge of the field and its text.
 */
@Composable
internal fun ProblemHint(
    pointer: Offset?,
    diagnostics: List<Diagnostic>,
    layout: TextLayoutResult?,
    inset: Float,
) {
    if (pointer == null || layout == null) return
    val (found, box) =
        diagnostics.firstNotNullOfOrNull { diagnostic ->
            boxesOf(diagnostic, layout).firstOrNull { it.contains(pointer) }?.let { diagnostic to it }
        } ?: return
    val colors = RuiTheme.colors
    val labels = RuiTheme.labels.log
    val (word, tint) =
        when (found.severity) {
            DiagnosticSeverity.Error -> labels.error to colors.errorTint
            DiagnosticSeverity.Warning -> labels.warning to colors.warningTint
            DiagnosticSeverity.Info -> labels.info to colors.surfaceRaised
        }
    val at = IntOffset((box.left + inset).roundToInt(), (box.bottom + inset).roundToInt())
    Popup(offset = at) {
        Label(
            "$word: ${found.message}",
            Modifier
                .widthIn(max = rem(24f))
                .surface(Radius.sm, colors.surfaceRaised)
                .surface(Radius.sm, tint, found.severity.colour(colors))
                .padding(horizontal = rem(0.625f), vertical = rem(0.375f)),
            RuiTheme.typography.sm,
        )
    }
}
