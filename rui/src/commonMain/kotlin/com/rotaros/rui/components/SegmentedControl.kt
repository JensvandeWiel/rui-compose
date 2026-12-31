package com.rotaros.rui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.dimmed
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.rememberRoving
import com.rotaros.rui.foundation.rovingItem
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** One of a few short options side by side. A marker slides to the chosen one. */
@Composable
public fun <T> SegmentedControl(
    options: List<Option<T>>,
    value: T,
    onValueChange: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    size: ControlSize = ControlSize.Md,
    hideLabel: Boolean = false,
    enabled: Boolean = true,
    native: Boolean = RuiTheme.nativeControls,
) {
    val selected = options.indexOfFirst { it.value == value }
    // The system's control takes words or icons, not both.
    if (native && hasSystemControls && options.none { it.icon != null }) {
        Column(modifier.dimmed(enabled), verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
            if (!hideLabel) FieldLabel(label)
            NativeSegments(
                options.map { it.label },
                options.map { enabled && it.enabled },
                selected,
                { onValueChange(options[it].value) },
                Modifier.fillMaxWidth().height(rem(2f)).semantics { contentDescription = label },
            )
        }
        return
    }
    val roving =
        rememberRoving(
            count = options.size,
            tabStop = selected,
            enabled = { enabled && options[it].enabled },
            onMove = { onValueChange(options[it].value) },
        )
    val bounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val target = bounds[selected]
    val left by animateFloatAsState(target?.first ?: 0f, RuiTheme.motion.spec(), label = "left")
    val width by animateFloatAsState(target?.second ?: 0f, RuiTheme.motion.spec(), label = "width")
    val colors = RuiTheme.colors
    val marker = colors.surfaceRaised
    val edge = colors.borderStrong
    val line = Metrics.border
    Column(modifier.dimmed(enabled), verticalArrangement = Arrangement.spacedBy(rem(0.5f))) {
        if (!hideLabel) FieldLabel(label)
        Row(
            Modifier
                .surface(Radius.full, colors.surface, colors.border)
                .padding(rem(0.25f))
                .selectableGroup()
                .semantics { contentDescription = label }
                .drawBehind {
                    if (target == null) return@drawBehind
                    val corner = CornerRadius(this.size.height / 2)
                    val area = Size(width, this.size.height)
                    drawRoundRect(marker, Offset(left, 0f), area, corner)
                    drawRoundRect(
                        edge,
                        Offset(left, 0f),
                        area,
                        corner,
                        androidx.compose.ui.graphics.drawscope
                            .Stroke(line.toPx()),
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(rem(0.1875f)),
        ) {
            options.forEachIndexed { index, option ->
                val source = choiceSource()
                val works = enabled && option.enabled
                val strong = index == selected || source.hovered(works)
                Row(
                    Modifier
                        .onGloballyPositioned {
                            val box = it.boundsInParent()
                            bounds[index] = box.left to box.width
                        }.dimmed(option.enabled)
                        .heightIn(min = Metrics.control(if (size == ControlSize.Md) ControlSize.Sm else size))
                        .focusRing(source, Radius.full)
                        .rovingItem(roving, index)
                        .selectable(index == selected, source, null, works, Role.RadioButton) {
                            onValueChange(option.value)
                        }.padding(horizontal = rem(1.0625f)),
                    horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val color = if (strong) colors.foreground else colors.mutedForeground
                    option.icon?.let { Icon(it, tint = color) }
                    Label(option.label, style = RuiTheme.typography.sm, color = color, weight = FontWeight.Medium)
                }
            }
        }
    }
}
