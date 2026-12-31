package com.rotaros.rui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.rotaros.rui.foundation.Content
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.control
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

public class AccordionSection(
    public val key: String,
    public val title: String,
    public val enabled: Boolean = true,
    /** Behind the title, such as a count. It is part of the header, so no controls. */
    public val end: (@Composable () -> Unit)? = null,
    public val content: @Composable () -> Unit,
)

/** One box with lines between the sections, or only their titles. */
public enum class AccordionVariant { Framed, Ghost }

/** Titles that open their panel. One at a time, unless [multiple]. A [header] stands above the sections. */
@Composable
public fun Accordion(
    sections: List<AccordionSection>,
    open: Set<String>,
    onOpenChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    variant: AccordionVariant = AccordionVariant.Framed,
    header: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = RuiTheme.colors
    val framed = variant == AccordionVariant.Framed
    val box =
        if (framed) Modifier.surface(Radius.md, colors.surfaceRaised, colors.border).clip(Radius.md) else Modifier
    val inline = rem(if (framed) 0.75f else 0.5f)
    Column(modifier.then(box)) {
        if (header != null) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = Metrics.control(ControlSize.Md)).padding(horizontal = inline),
                horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                verticalAlignment = Alignment.CenterVertically,
                content = header,
            )
            if (framed) Separator()
        }
        sections.forEachIndexed { index, section ->
            val expanded = section.key in open
            val toggle = {
                val rest = if (multiple) open else emptySet()
                onOpenChange(if (expanded) open - section.key else rest + section.key)
            }
            // The tint and the ring follow the corners of the frame.
            val first = index == 0 && header == null
            val last = index == sections.lastIndex && !expanded
            val shape = if (framed) framedShape(first, last) else Radius.md
            Header(section, expanded, framed, shape, inline, toggle)
            AnimatedVisibility(
                expanded,
                enter = expandVertically(RuiTheme.motion.spec(), Alignment.Top),
                exit = shrinkVertically(RuiTheme.motion.spec(), Alignment.Top),
            ) {
                Column(Modifier.padding(start = inline, end = inline, top = rem(0.25f), bottom = rem(0.75f))) {
                    Content(style = RuiTheme.typography.sm) { section.content() }
                }
            }
            if (framed && index < sections.lastIndex) Separator()
        }
    }
}

@Composable
private fun framedShape(
    first: Boolean,
    last: Boolean,
): Shape {
    // Inside the border, so a little smaller than the frame.
    val corner = rem(0.5625f)
    val none = rem(0f)
    val top = if (first) corner else none
    val bottom = if (last) corner else none
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
private fun Header(
    section: AccordionSection,
    expanded: Boolean,
    framed: Boolean,
    shape: Shape,
    inline: Dp,
    toggle: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val colors = RuiTheme.colors
    val tint = if (source.hovered(section.enabled)) colors.hoverTint else colors.hoverTint.copy(alpha = 0f)
    val turn by animateFloatAsState(if (expanded) 180f else 0f, RuiTheme.motion.spec(), label = "chevron")
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = Metrics.control(ControlSize.Md))
            .control(source, shape, section.enabled, insetRing = true, onClick = toggle)
            .semantics {
                if (expanded) {
                    collapse {
                        toggle()
                        true
                    }
                } else {
                    expand {
                        toggle()
                        true
                    }
                }
            }.surface(shape, tint)
            .padding(horizontal = inline),
        horizontalArrangement = Arrangement.spacedBy(rem(0.75f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Without a frame the arrow stands before the title, where it marks the line as a section.
        if (!framed) Icon(RuiIcons.ChevronRight, Modifier.rotate(turn / 2), tint = colors.mutedForeground)
        Label(section.title, Modifier.weight(1f), RuiTheme.typography.sm, weight = FontWeight.Medium)
        section.end?.invoke()
        if (framed) Icon(RuiIcons.ChevronDown, Modifier.rotate(turn), tint = colors.mutedForeground)
    }
}
