package com.rotaros.rui.markdown

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.rotaros.rui.theme.RuiTheme
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

private val safeSchemes = listOf("http://", "https://", "mailto:")

private class InlineStyles(
    val code: SpanStyle,
    val link: TextLinkStyles,
)

/** The text of a paragraph, heading or table cell. Raw HTML is shown as text, never run. */
@Composable
internal fun inline(
    node: ASTNode,
    source: String,
): AnnotatedString {
    val colors = RuiTheme.colors
    val styles =
        InlineStyles(
            SpanStyle(fontFamily = RuiTheme.typography.mono, background = colors.hoverTint),
            TextLinkStyles(
                style = SpanStyle(textDecoration = TextDecoration.Underline),
                hoveredStyle = SpanStyle(color = colors.accent, textDecoration = TextDecoration.Underline),
                focusedStyle = SpanStyle(background = colors.hoverTint, color = colors.accent),
            ),
        )
    return buildAnnotatedString { children(node.children, source, styles) }
}

private fun AnnotatedString.Builder.children(
    nodes: List<ASTNode>,
    source: String,
    styles: InlineStyles,
) {
    for (node in nodes) append(node, source, styles)
}

private fun AnnotatedString.Builder.append(
    node: ASTNode,
    source: String,
    styles: InlineStyles,
) {
    fun inner(marker: (ASTNode) -> Boolean) = node.children.filterNot(marker)
    when (node.type) {
        MarkdownElementTypes.EMPH ->
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                children(inner { it.type == MarkdownTokenTypes.EMPH }, source, styles)
            }
        MarkdownElementTypes.STRONG ->
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                children(inner { it.type == MarkdownTokenTypes.EMPH }, source, styles)
            }
        GFMElementTypes.STRIKETHROUGH ->
            withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                children(inner { it.type == GFMTokenTypes.TILDE }, source, styles)
            }
        MarkdownElementTypes.CODE_SPAN ->
            withStyle(styles.code) { append(node.getTextInNode(source).toString().trim('`')) }
        MarkdownElementTypes.INLINE_LINK -> {
            val label = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
            val url =
                node.children
                    .firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
                    ?.getTextInNode(source)
                    ?.toString()
                    .orEmpty()
            val text =
                label
                    ?.children
                    ?.drop(1)
                    ?.dropLast(1)
                    .orEmpty()
            // Other schemes, such as file or javascript, could run something on a click.
            if (safeSchemes.any { url.startsWith(it, ignoreCase = true) }) {
                withLink(LinkAnnotation.Url(url, styles.link)) { children(text, source, styles) }
            } else {
                children(text, source, styles)
            }
        }
        MarkdownTokenTypes.EOL -> append(" ")
        MarkdownTokenTypes.BLOCK_QUOTE -> Unit
        else ->
            if (node.children.isEmpty()) {
                append(node.getTextInNode(source).toString())
            } else {
                children(node.children, source, styles)
            }
    }
}
