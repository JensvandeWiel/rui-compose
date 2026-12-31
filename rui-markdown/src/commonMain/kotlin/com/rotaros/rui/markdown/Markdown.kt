package com.rotaros.rui.markdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.TextScale
import com.rotaros.rui.theme.rem
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser

/** Markdown as rui components: CommonMark with GitHub's tables, task lists and strikethrough. */
@Composable
public fun Markdown(
    text: String,
    modifier: Modifier = Modifier,
    scale: TextScale = TextScale.Md,
) {
    val tree = remember(text) { MarkdownParser(GFMFlavourDescriptor()).buildMarkdownTreeFromString(text) }
    SelectionContainer(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(rem(1f))) {
            Blocks(tree.children, text, scale)
        }
    }
}
