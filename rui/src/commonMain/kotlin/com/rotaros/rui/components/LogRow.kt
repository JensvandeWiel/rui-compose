package com.rotaros.rui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.terminal.AnsiColor
import com.rotaros.rui.terminal.BufferedLine
import com.rotaros.rui.terminal.LogLevel
import com.rotaros.rui.theme.LogLabels
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** The colours of the theme rather than the raw sixteen, which do not all contrast enough in light and dark. */
private fun AnsiColor.themed(colors: RuiColors): Color =
    when (this) {
        AnsiColor.Black -> colors.mutedForeground
        AnsiColor.Red -> colors.error
        AnsiColor.Green -> colors.success
        AnsiColor.Yellow -> colors.codeNumber
        AnsiColor.Blue -> colors.codeKeyword
        AnsiColor.Magenta -> colors.codeFunction
        AnsiColor.Cyan -> colors.codeString
        AnsiColor.White -> colors.foreground
    }

private fun LogLevel?.themed(colors: RuiColors): Color =
    when (this) {
        LogLevel.Debug -> colors.mutedForeground
        LogLevel.Success -> colors.success
        LogLevel.Warning -> colors.codeNumber
        LogLevel.Error -> colors.error
        LogLevel.Info, null -> colors.foreground
    }

internal fun LogLevel.named(labels: LogLabels): String =
    when (this) {
        LogLevel.Debug -> labels.debug
        LogLevel.Info -> labels.info
        LogLevel.Success -> labels.success
        LogLevel.Warning -> labels.warning
        LogLevel.Error -> labels.error
    }

private fun styled(
    line: BufferedLine,
    finds: List<IntRange>,
    colors: RuiColors,
): AnnotatedString =
    buildAnnotatedString {
        for (span in line.spans) {
            val weight = if (span.bold) FontWeight.Bold else null
            withStyle(SpanStyle(color = span.color?.themed(colors) ?: Color.Unspecified, fontWeight = weight)) {
                append(span.text)
            }
        }
        for (find in finds) {
            val mark = SpanStyle(color = colors.accentForeground, background = colors.accent)
            addStyle(mark, find.first, find.last + 1)
        }
    }

private const val NUMBER_WIDTH = 6
private const val TIME_WIDTH = 8
private const val GAP = "  "

internal data class RowLook(
    val style: TextStyle,
    val wrap: Boolean,
    val lineNumbers: Boolean,
    /** Whether there is a column of times: asked for, and a line has one. */
    val timestamps: Boolean,
    /** The width of one character. */
    val character: TextUnit = TextUnit.Unspecified,
    /** Whether a line shows its time; else its column stays empty. */
    val timed: (BufferedLine) -> Boolean = { true },
) {
    fun indent(characters: Int): TextIndent =
        if (wrap && character.isSpecified) TextIndent(restLine = character * characters) else TextIndent.None
}

@Composable
internal fun LogRow(
    line: BufferedLine,
    find: ((String) -> List<IntRange>)?,
    chosen: Boolean,
    look: RowLook,
    modifier: Modifier = Modifier,
) {
    val colors = RuiTheme.colors
    val level = line.level
    val levelName = level?.named(RuiTheme.labels.log)
    val text = remember(line, find, colors) { styled(line, find?.invoke(line.plain).orEmpty(), colors) }
    // The font has one width, so padding makes columns of what comes before the text.
    val before =
        buildString {
            if (look.lineNumbers) append("${line.id + 1}".padStart(NUMBER_WIDTH) + GAP)
            if (look.timestamps) {
                append(
                    line.line.time
                        .takeIf { look.timed(line) }
                        .orEmpty()
                        .padEnd(TIME_WIDTH) + GAP,
                )
            }
        }
    val tint = if (chosen) colors.foreground.copy(alpha = RuiColors.TINT_SELECTED) else Color.Transparent
    val shown =
        if (before.isEmpty()) {
            text
        } else {
            buildAnnotatedString {
                withStyle(SpanStyle(color = colors.mutedForeground)) { append(before) }
                append(text)
            }
        }
    Label(
        shown,
        modifier
            .fillMaxWidth()
            .surface(RectangleShape, tint)
            .padding(horizontal = rem(0.75f))
            .semantics {
                selected = chosen
                // The colour is not the only sign of the level.
                if (levelName != null) contentDescription = "$levelName: ${line.plain}"
            },
        // A wrapped line goes on in the column of the text.
        look.style.copy(textIndent = look.indent(before.length)),
        level.themed(colors),
        maxLines = if (look.wrap) Int.MAX_VALUE else 1,
    )
}
