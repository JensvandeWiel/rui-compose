package com.rotaros.rui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** A page under a [SidebarItem], in its `subItems`. */
@Composable
public fun SidebarSubItem(
    label: String,
    onClick: () -> Unit,
    current: Boolean = false,
    enabled: Boolean = true,
) {
    val sidebar = LocalSidebar.current
    SidebarControl(
        {
            onClick()
            sidebar.chosen()
        },
        current = current,
        enabled = enabled,
        minHeight = rem(2.25f),
    ) {
        ItemText(label, Modifier.weight(1f), FontWeight.Normal)
    }
}

/** Collapses the sidebar to its icons, and back. Put it in a [SidebarGroup]. */
@Composable
public fun SidebarToggle() {
    val sidebar = LocalSidebar.current
    // The drawer is closed as a whole instead.
    if (sidebar.inDrawer) return
    val labels = RuiTheme.labels
    val name = if (sidebar.collapsed) labels.expandSidebar else labels.collapseSidebar
    SidebarItem(name, RuiIcons.PanelLeft, onClick = { sidebar.state.collapsed = !sidebar.state.collapsed })
}

@Composable
internal fun SubItems(
    open: Boolean,
    content: @Composable () -> Unit,
) {
    val motion = RuiTheme.motion
    AnimatedVisibility(
        open,
        enter = expandVertically(motion.spec(), Alignment.Top) + fadeIn(motion.spec()),
        exit = shrinkVertically(motion.spec(), Alignment.Top) + fadeOut(motion.spec()),
    ) {
        // Lined up with the text of the item above.
        Column(
            Modifier.padding(start = rem(2.75f), top = rem(0.25f)),
            verticalArrangement = Arrangement.spacedBy(rem(0.25f)),
        ) {
            content()
        }
    }
}
