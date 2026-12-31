package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.rotaros.rui.syntax.Grammar
import com.rotaros.rui.syntax.Token
import com.rotaros.rui.syntax.TokenKind
import com.rotaros.rui.syntax.lineStarts
import com.rotaros.rui.syntax.lines
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme

internal fun TokenKind.style(colors: RuiColors): SpanStyle =
    when (this) {
        TokenKind.Keyword -> SpanStyle(colors.codeKeyword)
        TokenKind.Text -> SpanStyle(colors.codeString)
        TokenKind.Number -> SpanStyle(colors.codeNumber)
        TokenKind.Function -> SpanStyle(colors.codeFunction)
        TokenKind.Comment -> SpanStyle(colors.mutedForeground, fontStyle = FontStyle.Italic)
        TokenKind.Punctuation -> SpanStyle(colors.mutedForeground)
    }

/** The lines of a text, coloured with a grammar. */
internal fun colouredBy(
    grammar: Grammar<*>?,
    lines: List<String>,
    colors: RuiColors,
): List<AnnotatedString> {
    val tokens = grammar?.lines(lines.joinToString("\n"))
    return lines.mapIndexed { line, text ->
        val spans =
            tokens?.getOrNull(line)?.map { AnnotatedString.Range(it.kind.style(colors), it.start, it.end) }
        AnnotatedString(text, spans.orEmpty())
    }
}

/** Colours the text of a field with a grammar. The text itself is not changed, so every offset stays. */
@Composable
internal fun rememberColouring(
    text: String,
    grammar: Grammar<*>?,
): VisualTransformation {
    val colors = RuiTheme.colors
    return remember(text, grammar, colors) {
        val spans =
            grammar?.let { known ->
                val starts = lineStarts(text)
                known.lines(text).flatMapIndexed { line: Int, tokens: List<Token> ->
                    tokens.map {
                        AnnotatedString.Range(it.kind.style(colors), starts[line] + it.start, starts[line] + it.end)
                    }
                }
            }
        val coloured = AnnotatedString(text, spans.orEmpty())
        VisualTransformation { original ->
            // The field may ask for a newer text than this one before it is composed again.
            val shown = if (original.text == text) coloured else original
            TransformedText(shown, OffsetMapping.Identity)
        }
    }
}
