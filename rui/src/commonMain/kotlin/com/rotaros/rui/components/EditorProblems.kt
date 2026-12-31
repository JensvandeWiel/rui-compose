package com.rotaros.rui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.syntax.Diagnostic
import com.rotaros.rui.syntax.DiagnosticSeverity
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.withNumber
import androidx.compose.foundation.layout.Column as Stack

/** The problems as a list, so the underlines in the text are not the only sign. */
@Composable
internal fun EditorProblems(
    diagnostics: List<Diagnostic>,
    showLines: Boolean,
    onChoose: (Diagnostic) -> Unit,
) {
    if (diagnostics.isEmpty()) return
    val labels = RuiTheme.labels
    val words = labels.editor
    var open by remember { mutableStateOf(true) }
    val state = if (open) labels.log.expanded else labels.log.collapsed
    val count =
        if (diagnostics.size == 1) words.problem else words.problems.withNumber(diagnostics.size)
    Separator()
    ProblemRow({ open = !open }, RectangleShape, Modifier.semantics { stateDescription = state }) {
        Icon(if (open) RuiIcons.ChevronDown else RuiIcons.ChevronRight)
        Label(count, style = RuiTheme.typography.sm, weight = FontWeight.Medium)
    }
    if (!open) return
    Separator()
    ScrollArea(Modifier.fillMaxWidth().heightIn(max = rem(8f))) {
        Stack(Modifier.padding(rem(0.25f))) {
            for (diagnostic in diagnostics) Problem(diagnostic, showLines) { onChoose(diagnostic) }
        }
    }
}

@Composable
private fun Problem(
    diagnostic: Diagnostic,
    showLine: Boolean,
    onClick: () -> Unit,
) {
    val labels = RuiTheme.labels
    val colors = RuiTheme.colors
    val style = RuiTheme.typography.sm
    val (icon, word) =
        when (diagnostic.severity) {
            DiagnosticSeverity.Error -> RuiIcons.CircleAlert to labels.log.error
            DiagnosticSeverity.Warning -> RuiIcons.TriangleAlert to labels.log.warning
            DiagnosticSeverity.Info -> RuiIcons.Info to labels.log.info
        }
    val line = labels.editor.line.withNumber(diagnostic.line)
    // The line stays in the name, also when it is not shown.
    val name = "$word, $line: ${diagnostic.message}"
    ProblemRow(onClick, Radius.sm, Modifier.semantics { contentDescription = name }) {
        Icon(icon, tint = diagnostic.severity.colour(colors))
        if (showLine) Label(line, style = style, color = colors.mutedForeground)
        Label(diagnostic.message, Modifier.weight(1f), style)
    }
}

@Composable
private fun ProblemRow(
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val tint =
        if (source.hovered()) RuiTheme.colors.foreground.copy(alpha = RuiColors.TINT_HOVER) else Color.Transparent
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.control(ControlSize.Sm))
            .control(source, shape, insetRing = true, onClick = onClick)
            .surface(shape, tint)
            .padding(horizontal = rem(0.5f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
