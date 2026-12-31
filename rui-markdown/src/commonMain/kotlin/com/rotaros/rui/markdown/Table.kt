package com.rotaros.rui.markdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.components.Separator
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

@Composable
internal fun Table(
    node: ASTNode,
    source: String,
) {
    Column(Modifier.fillMaxWidth()) {
        for (row in node.children) {
            val header = row.type == GFMElementTypes.HEADER
            if (!header && row.type != GFMElementTypes.ROW) continue
            Row(Modifier.padding(vertical = rem(0.5f)), horizontalArrangement = Arrangement.spacedBy(rem(0.75f))) {
                for (cell in row.children.filter { it.type == GFMTokenTypes.CELL }) {
                    Label(
                        inline(cell, source),
                        Modifier.weight(1f),
                        RuiTheme.typography.sm,
                        weight = if (header) FontWeight.Medium else null,
                    )
                }
            }
            Separator()
        }
    }
}
