package com.rotaros.rui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import com.rotaros.rui.foundation.fade
import com.rotaros.rui.foundation.focusRing
import com.rotaros.rui.foundation.hovered
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Metrics
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A setting that is on or off at once. `Sm` makes the row lower. */
@Composable
public fun Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hideLabel: Boolean = false,
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    native: Boolean = RuiTheme.nativeControls,
    size: ControlSize = ControlSize.Md,
) {
    if (native && hasSystemControls) {
        ChoiceRow(label, modifier, Modifier, hideLabel, hint, error, enabled, controlWidth = 4f) {
            NativeSwitch(checked, onCheckedChange, label, enabled, Modifier.size(rem(4f), rem(1.9375f)))
        }
        return
    }
    val source = choiceSource()
    val toggle =
        Modifier
            .heightIn(min = Metrics.control(size))
            .hoverable(source, enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .toggleable(checked, source, indication = null, enabled = enabled, role = Role.Switch) {
                onCheckedChange(it)
            }
    ChoiceRow(label, modifier, toggle, hideLabel, hint, error, enabled, controlWidth = 2.5f) {
        val colors = RuiTheme.colors
        val border =
            when {
                error != null -> colors.error
                checked -> colors.accent
                source.hovered(enabled) -> colors.foreground
                else -> colors.borderStrong
            }
        val position by animateDpAsState(
            if (checked) rem(1f) else rem(0f),
            RuiTheme.motion.spec(),
            label = "thumb",
        )
        Box(
            Modifier
                .focusRing(source, Radius.full)
                .width(rem(2.5f))
                .height(rem(1.5f))
                .surface(Radius.full, fade(if (checked) colors.accent else colors.surfaceRaised), fade(border)),
            contentAlignment = Alignment.CenterStart,
        ) {
            val thumb = if (checked) colors.accentForeground else colors.mutedForeground
            Box(Modifier.offset(x = rem(0.25f) + position).size(rem(1f)).surface(Radius.full, fade(thumb)))
        }
    }
}
