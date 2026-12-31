package com.rotaros.rui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.surface
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.ControlSize
import com.rotaros.rui.theme.Radius
import com.rotaros.rui.theme.RuiColors
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** What can be done with the selected things. It shows while [count] is above 0. */
@Composable
public fun BulkActionBar(
    count: Int,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    /** Says what the bar is about instead of how many are selected, such as "3 unsaved changes". */
    label: String? = null,
    actions: @Composable () -> Unit,
) {
    if (count == 0) return
    FlowRow(
        modifier
            .fillMaxWidth()
            .surface(Radius.lg, RuiTheme.colors.accent.copy(alpha = RuiColors.TINT_SELECTED))
            .padding(horizontal = rem(1f), vertical = rem(0.375f)),
        horizontalArrangement = Arrangement.spacedBy(rem(0.5f)),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Label(
            label ?: "$count ${RuiTheme.labels.selected}",
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            RuiTheme.typography.sm,
            weight = FontWeight.Medium,
        )
        actions()
        IconButton(RuiIcons.X, RuiTheme.labels.clear, onClear, size = ControlSize.Sm)
    }
}
