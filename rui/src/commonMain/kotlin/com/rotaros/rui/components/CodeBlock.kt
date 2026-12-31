package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.setText
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.syntax.diffLines
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SHOWN_FOR = 2000L

/** Lines of code with syntax colours, under a [label] such as a file name, with a button that copies them. */
@Composable
public fun CodeBlock(
    code: String,
    label: String,
    modifier: Modifier = Modifier,
    language: String = "text",
    lineNumbers: Boolean = false,
    copyable: Boolean = true,
    /** An earlier text: what was removed and added since shows as a diff. Copying still gives [code]. */
    compareTo: String? = null,
) {
    val text = code.removeSuffix("\n")
    val colors = RuiTheme.colors
    val shape = Radius.lg
    Column(modifier.surface(shape, colors.surfaceRaised, colors.border).clip(shape)) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = Metrics.control(ControlSize.Md))
                .padding(start = rem(1f), end = rem(0.25f)),
            horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(label, Modifier.weight(1f), RuiTheme.typography.sm, weight = FontWeight.Medium)
            if (copyable) CopyButton(text)
        }
        Separator()
        // Code reads left to right in every language.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints {
                val viewport = maxWidth
                ScrollArea(orientation = ScrollOrientation.Both, label = label) {
                    if (compareTo == null) {
                        Lines(text, language, lineNumbers)
                    } else {
                        val diff = remember(compareTo, text) { diffLines(compareTo.removeSuffix("\n"), text) }
                        val wide = Modifier.widthIn(min = viewport).width(IntrinsicSize.Max)
                        val colour = { lines: List<String> -> lines.map { highlight(it, language, colors) } }
                        DiffView(diff, colour, wide.padding(vertical = rem(0.5f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun Lines(
    text: String,
    language: String,
    lineNumbers: Boolean,
) {
    val colors = RuiTheme.colors
    val style = RuiTheme.typography.sm.copy(fontFamily = RuiTheme.typography.mono, color = colors.foreground)
    val highlighted = remember(text, language, colors) { highlight(text, language, colors) }
    Row(Modifier.padding(rem(1f)), horizontalArrangement = Arrangement.spacedBy(rem(1f))) {
        if (lineNumbers) {
            DisableSelection {
                val numbers = (1..text.count { it == '\n' } + 1).joinToString("\n")
                BasicText(numbers, style = style.copy(color = colors.mutedForeground, textAlign = TextAlign.End))
            }
        }
        SelectionContainer { BasicText(highlighted, style = style, softWrap = false) }
    }
}

@Composable
private fun CopyButton(text: String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(0) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied == 0) return@LaunchedEffect
        shown = true
        delay(SHOWN_FOR)
        shown = false
    }
    Button(
        text = if (shown) RuiTheme.labels.copied else RuiTheme.labels.copy,
        onClick = {
            scope.launch {
                clipboard.setText(text)
                copied++
            }
        },
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        icon = if (shown) RuiIcons.Check else RuiIcons.Copy,
        variant = ButtonVariant.Ghost,
        size = ControlSize.Sm,
        enabled = text.isNotEmpty(),
    )
}
