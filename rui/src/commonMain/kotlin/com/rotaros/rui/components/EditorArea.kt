package com.rotaros.rui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.DiagnosticSeverity
import com.rotaros.rui.syntax.Grammar
import com.rotaros.rui.syntax.lineStarts
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

internal fun DiagnosticSeverity.colour(colors: RuiColors) =
    when (this) {
        DiagnosticSeverity.Error -> colors.error
        DiagnosticSeverity.Warning -> colors.codeNumber
        DiagnosticSeverity.Info -> colors.mutedForeground
    }

/** How a problem is marked in the text of a `CodeEditor`. */
public enum class ProblemUnderline { Wavy, Straight }

internal data class EditorLook(
    val label: String,
    val grammar: Grammar<*>?,
    val diagnostics: List<Diagnostic>,
    val changed: Set<Int>,
    val lineNumbers: Boolean,
    val wrap: Boolean,
    val enabled: Boolean,
    val readOnly: Boolean,
    val underline: ProblemUnderline,
)

/** The text of a `CodeEditor` with the line numbers beside it and the problems underlined. */
@Composable
internal fun EditorArea(
    controller: EditorController,
    look: EditorLook,
    source: MutableInteractionSource,
    field: Modifier,
    modifier: Modifier = Modifier,
) {
    val colors = RuiTheme.colors
    val typography = RuiTheme.typography
    val style = typography.sm.copy(fontFamily = typography.mono, color = colors.foreground)
    val down = rememberScrollState()
    val sideways = rememberScrollState()
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val colouring = rememberColouring(controller.field.text, look.grammar)
    val error = look.diagnostics.firstOrNull { it.severity == DiagnosticSeverity.Error }?.message
    val pad = rem(0.5f)
    val inset = with(LocalDensity.current) { pad.toPx() }
    var pointer by remember { mutableStateOf<Offset?>(null) }
    Reveal(controller, layout, down, sideways)

    BoxWithConstraints(modifier) {
        val height = maxHeight
        Row(Modifier.fillMaxSize().verticalScroll(down)) {
            if (look.lineNumbers) Gutter(controller.field.text, look, layout, style, down, height)
            BoxWithConstraints(Modifier.weight(1f)) {
                val width = maxWidth
                Box(if (look.wrap) Modifier.width(width) else Modifier.horizontalScroll(sideways)) {
                    BasicTextField(
                        controller.field,
                        controller::edit,
                        field
                            .widthIn(min = width)
                            .heightIn(min = height)
                            .padding(pad)
                            .pointed { pointer = it }
                            .underlines(controller.field.text, look, layout)
                            .semantics {
                                contentDescription = look.label
                                if (error != null) error(error)
                            },
                        enabled = look.enabled,
                        readOnly = look.readOnly,
                        textStyle = style,
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                        visualTransformation = colouring,
                        onTextLayout = { layout = it },
                        interactionSource = source,
                        cursorBrush = SolidColor(colors.foreground),
                    )
                    ProblemHint(pointer, look.diagnostics, layout, inset)
                }
            }
        }
        Scrollbar(down, Orientation.Vertical, true, Modifier.matchParentSize())
        Scrollbar(sideways, Orientation.Horizontal, true, Modifier.matchParentSize())
    }
}

/** Scrolls to the selection after a jump. */
@Composable
private fun Reveal(
    controller: EditorController,
    layout: TextLayoutResult?,
    down: ScrollState,
    sideways: ScrollState,
) {
    LaunchedEffect(controller.jumps) {
        val result = layout ?: return@LaunchedEffect
        if (controller.jumps == 0) return@LaunchedEffect
        val caret =
            result.getCursorRect(
                controller.field.selection.min
                    .coerceAtMost(result.layoutInput.text.length),
            )
        // A third from the top and the side, so what is around it shows too.
        down.scrollTo((caret.top - down.viewportSize / AROUND).toInt())
        sideways.scrollTo((caret.left - sideways.viewportSize / AROUND).toInt())
    }
}

private const val AROUND = 3f

/** Numbers, a `+` for a changed line and a dot for a problem; only those in view are drawn. */
@Composable
private fun Gutter(
    text: String,
    look: EditorLook,
    layout: TextLayoutResult?,
    style: TextStyle,
    scroll: ScrollState,
    least: Dp,
) {
    val colors = RuiTheme.colors
    val measurer = rememberTextMeasurer()
    val starts = remember(text) { lineStarts(text) }
    val muted = style.copy(color = colors.mutedForeground)
    val digit = remember(muted) { measurer.measure("0", muted).size.width }
    val pad = rem(0.5f)
    val dot = rem(0.1875f)
    val wide =
        with(LocalDensity.current) {
            (digit * (starts.size.toString().length + MARKS)).toDp()
        }
    // A vertical scroll gives no height to fill, so the gutter takes that of the text.
    val tall = with(LocalDensity.current) { (layout?.size?.height ?: 0).toDp() } + pad * 2
    Box(
        Modifier.width(wide + pad).height(maxOf(tall, least)).clipToBounds().drawBehind {
            val result = layout ?: return@drawBehind
            if (result.layoutInput.text.text != text) return@drawBehind
            val above = pad.toPx()
            val first = result.getLineForVerticalPosition(scroll.value.toFloat())
            val last = result.getLineForVerticalPosition((scroll.value + scroll.viewportSize).toFloat())
            val from = starts.binarySearch(result.getLineStart(first)).let { if (it >= 0) it else -it - 2 }
            for (index in from.coerceAtLeast(0)..starts.lastIndex) {
                val row = result.getLineForOffset(starts[index])
                if (row > last) break
                val top = above + result.getLineTop(row)
                val number = measurer.measure("${index + 1}", muted)
                drawText(number, topLeft = Offset(size.width - digit - number.size.width, top))
                if (index + 1 in look.changed) {
                    drawText(measurer.measure("+", style.copy(color = colors.accent)), topLeft = Offset(above / 2, top))
                }
                val problem = look.diagnostics.firstOrNull { it.line == index + 1 } ?: continue
                val middle = top + number.size.height / 2f
                drawCircle(problem.severity.colour(colors), dot.toPx(), Offset(digit * MARK_AT, middle))
            }
        },
    )
}

private const val MARKS = 4
private const val MARK_AT = 1.75f
