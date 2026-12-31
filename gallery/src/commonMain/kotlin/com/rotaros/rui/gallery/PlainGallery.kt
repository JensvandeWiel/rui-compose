package com.rotaros.rui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.IconButton
import com.rotaros.rui.components.ItemList
import com.rotaros.rui.components.ListItem
import com.rotaros.rui.components.ScrollArea
import com.rotaros.rui.foundation.Icon
import com.rotaros.rui.foundation.Label
import com.rotaros.rui.icons.RuiIcons
import com.rotaros.rui.theme.RuiTheme
import com.rotaros.rui.theme.darkColors
import com.rotaros.rui.theme.lightColors
import com.rotaros.rui.theme.rem
import com.rotaros.rui.theme.systemReducedMotion

/**
 * The gallery without a shell: a list of the pages, and one page at a time. The caller keeps [selected], so that its
 * own back gesture can leave a page.
 */
@Composable
fun PlainGallery(
    selected: String?,
    onSelect: (String?) -> Unit,
    onShell: () -> Unit,
) {
    RuiTheme(
        colors = if (galleryIsDark()) darkColors() else lightColors(),
        reducedMotion = systemReducedMotion(),
    ) {
        Box(Modifier.fillMaxSize().background(RuiTheme.colors.background).safeDrawingPadding()) {
            val page = pages.firstOrNull { it.name == selected }
            if (page == null) {
                PageList(onSelect, onShell)
            } else {
                Column(Modifier.fillMaxSize()) {
                    IconButton(RuiIcons.ChevronLeft, "Back", { onSelect(null) }, Modifier.padding(rem(0.5f)))
                    key(page.name) {
                        ScrollArea(Modifier.fillMaxWidth().weight(1f)) {
                            PageView(page, Modifier.fillMaxWidth().padding(rem(1f)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PageList(
    onSelect: (String) -> Unit,
    onShell: () -> Unit,
) {
    ScrollArea(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(rem(1f)), verticalArrangement = Arrangement.spacedBy(rem(0.75f))) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label("rui", Modifier.weight(1f), style = RuiTheme.typography.x2l)
                Button("App shell", onShell)
            }
            for (group in groups) {
                Label(group, style = RuiTheme.typography.sm, color = RuiTheme.colors.mutedForeground)
                ItemList(group, Modifier.fillMaxWidth()) {
                    val inGroup = pages.filter { it.group == group }
                    for (page in inGroup) {
                        ListItem(
                            page.name,
                            onClick = { onSelect(page.name) },
                            divider = page != inGroup.last(),
                            end = { Icon(RuiIcons.ChevronRight, tint = RuiTheme.colors.mutedForeground) },
                        )
                    }
                }
            }
        }
    }
}
