package com.rotaros.rui.markdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.components.Checkbox
import com.rotaros.rui.components.CodeBlock
import com.rotaros.rui.components.Separator
import com.rotaros.rui.components.TextScale
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

private val headings =
    mapOf(
        MarkdownElementTypes.ATX_1 to 1,
        MarkdownElementTypes.ATX_2 to 2,
        MarkdownElementTypes.ATX_3 to 3,
        MarkdownElementTypes.ATX_4 to 4,
        MarkdownElementTypes.ATX_5 to 5,
        MarkdownElementTypes.ATX_6 to 6,
        MarkdownElementTypes.SETEXT_1 to 1,
        MarkdownElementTypes.SETEXT_2 to 2,
    )

@Composable
internal fun Blocks(
    nodes: List<ASTNode>,
    source: String,
    scale: TextScale,
) {
    for (node in nodes) Block(node, source, scale)
}

@Composable
private fun Block(
    node: ASTNode,
    source: String,
    scale: TextScale,
) {
    val type = RuiTheme.typography
    val body =
        if (scale == TextScale.Sm) {
            type.sm
        } else if (scale == TextScale.Lg) {
            type.md
        } else {
            type.base
        }
    val level = headings[node.type]
    when {
        level != null -> Title(node, source, level)
        node.type == MarkdownElementTypes.PARAGRAPH -> Label(inline(node, source), style = body)
        node.type == MarkdownElementTypes.UNORDERED_LIST || node.type == MarkdownElementTypes.ORDERED_LIST ->
            Items(node, source, scale)
        node.type == MarkdownElementTypes.BLOCK_QUOTE -> Quote(node, source, scale)
        node.type == MarkdownElementTypes.CODE_FENCE || node.type == MarkdownElementTypes.CODE_BLOCK ->
            Code(node, source)
        node.type == MarkdownTokenTypes.HORIZONTAL_RULE -> Separator()
        node.type == GFMElementTypes.TABLE -> Table(node, source)
    }
}

@Composable
private fun Title(
    node: ASTNode,
    source: String,
    level: Int,
) {
    val type = RuiTheme.typography
    val style =
        when (level) {
            1 -> type.x2l
            2 -> type.xl
            3 -> type.lg
            4 -> type.base
            else -> type.sm
        }
    val content =
        node.children.firstOrNull {
            it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT
        } ?: return
    val text = inline(content, source)
    // The parser keeps the space after the # in the content.
    val start = text.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
    Label(
        text.subSequence(start, text.length),
        Modifier.semantics { heading() },
        style,
        weight = if (level >= 5) FontWeight.SemiBold else FontWeight.Medium,
    )
}

@Composable
private fun Items(
    list: ASTNode,
    source: String,
    scale: TextScale,
) {
    val ordered = list.type == MarkdownElementTypes.ORDERED_LIST
    Column(verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        list.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEachIndexed { index, item ->
            val box = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }
            val marker = if (ordered) "${index + 1}." else "•"
            Row {
                if (box == null) Label(marker, Modifier.width(rem(1.5f))) else Task(box, item, source)
                Column(verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
                    Blocks(item.children, source, scale)
                }
            }
        }
    }
}

/** The answer of a task list item, which cannot be changed here. */
@Composable
private fun Task(
    box: ASTNode,
    item: ASTNode,
    source: String,
) {
    val checked = 'x' in box.getTextInNode(source).toString().lowercase()
    val paragraph = item.children.firstOrNull { it.type == MarkdownElementTypes.PARAGRAPH }
    val name = paragraph?.let { inline(it, source).text.trim() }.orEmpty()
    Checkbox(checked, {}, name, Modifier.padding(end = rem(0.5f)), hideLabel = true, readOnly = true)
}

@Composable
private fun Quote(
    node: ASTNode,
    source: String,
    scale: TextScale,
) {
    val line = RuiTheme.colors.borderStrong
    val width = Metrics.borderThick
    Column(
        Modifier
            .drawBehind { drawLine(line, Offset.Zero, Offset(0f, size.height), width.toPx() * 2) }
            .padding(start = rem(1.5f)),
        verticalArrangement = Arrangement.spacedBy(rem(0.5f)),
    ) {
        Blocks(node.children, source, scale)
    }
}

@Composable
private fun Code(
    node: ASTNode,
    source: String,
) {
    val language =
        node.children
            .firstOrNull { it.type == MarkdownTokenTypes.FENCE_LANG }
            ?.getTextInNode(source)
            ?.toString()
            .orEmpty()
    val lines = node.getTextInNode(source).toString().lines()
    val code =
        if (node.type == MarkdownElementTypes.CODE_FENCE) {
            val closed = node.children.any { it.type == MarkdownTokenTypes.CODE_FENCE_END }
            lines.drop(1).dropLast(if (closed) 1 else 0).joinToString("\n")
        } else {
            lines.joinToString("\n") { it.removePrefix("    ") }
        }
    CodeBlock(code, language.ifEmpty { "code" }, Modifier.fillMaxWidth(), language)
}
