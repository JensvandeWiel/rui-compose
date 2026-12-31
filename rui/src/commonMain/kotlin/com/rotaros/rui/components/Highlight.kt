package com.rotaros.rui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import com.rotaros.rui.theme.RuiColors

private val kotlinTokens =
    Regex(
        """(?<comment>//[^\n]*|/\*[\s\S]*?\*/)""" +
            """|(?<string>${'"'}{3}[\s\S]*?${'"'}{3}|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])')""" +
            """|(?<keyword>\b(?:as|break|class|continue|data|do|else|enum|false|for|fun|if""" +
            """|import|in|interface|is|null|object|package|private""" +
            """|public|return|super|this|throw|true|try|typealias|val|var|when|while)\b)""" +
            """|(?<number>\b\d+(?:\.\d+)?[fL]?\b)""" +
            """|(?<function>\b[a-zA-Z_]\w*(?=\s*[({]))""" +
            """|(?<punctuation>[{}()\[\].,;:=+\-*/<>!&|?]+)""",
    )

/** Kotlin and JSON with syntax colours; other languages stay plain. */
internal fun highlight(
    code: String,
    language: String,
    colors: RuiColors,
): AnnotatedString {
    if (language !in setOf("kotlin", "kt", "kts", "json")) return AnnotatedString(code)
    val styles =
        mapOf(
            "comment" to SpanStyle(color = colors.mutedForeground, fontStyle = FontStyle.Italic),
            "string" to SpanStyle(color = colors.codeString),
            "keyword" to SpanStyle(color = colors.codeKeyword),
            "number" to SpanStyle(color = colors.codeNumber),
            "function" to SpanStyle(color = colors.codeFunction),
            "punctuation" to SpanStyle(color = colors.mutedForeground),
        )
    return buildAnnotatedString {
        append(code)
        for (match in kotlinTokens.findAll(code)) {
            val style = styles.entries.first { match.groups[it.key] != null }.value
            addStyle(style, match.range.first, match.range.last + 1)
        }
    }
}
