package com.rotaros.rui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.foundation.PopupSide
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.rem

/** Who is signed in, at the bottom of a sidebar. With a [menu] the whole thing is a button. */
@Composable
public fun SidebarUser(
    name: String,
    detail: String? = null,
    image: Painter? = null,
    menu: (@Composable MenuScope.() -> Unit)? = null,
) {
    val collapsed = LocalSidebar.current.collapsed
    val card: @Composable (onClick: () -> Unit) -> Unit = { onClick ->
        SidebarControl(onClick, padding = rem(0.5f), verticalPadding = rem(0.25f), name = name.takeIf { collapsed }) {
            Avatar(name, image = image, decorative = true)
            ItemRest(collapsed) {
                UserText(name, detail, Modifier.weight(1f))
                if (menu != null) Icon(RuiIcons.ChevronsUpDown, tint = RuiTheme.colors.mutedForeground)
            }
        }
    }
    if (menu == null) {
        card {}
        return
    }
    Menu(trigger = { state ->
        val trigger: @Composable () -> Unit = { card(state::toggle) }
        if (collapsed) Tooltip(name, side = PopupSide.End, content = trigger) else trigger()
    }, content = menu)
}

@Composable
private fun UserText(
    name: String,
    detail: String?,
    modifier: Modifier,
) {
    val tight = RuiTheme.typography.sm.copy(lineHeight = 1.25.em)
    Column(modifier) {
        Label(name, style = tight, color = RuiTheme.colors.foreground, weight = FontWeight.Medium, maxLines = 1)
        if (detail != null) {
            Label(
                detail,
                style = RuiTheme.typography.xs.copy(lineHeight = 1.25.em),
                color = RuiTheme.colors.mutedForeground,
                maxLines = 1,
            )
        }
    }
}
