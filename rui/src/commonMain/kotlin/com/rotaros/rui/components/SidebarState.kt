package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Whether the sidebar is collapsed to its icons, and on a narrow screen whether it is open. */
public class SidebarState(
    collapsed: Boolean = false,
) {
    public var collapsed: Boolean by mutableStateOf(collapsed)
    public var open: Boolean by mutableStateOf(false)
}

@Composable
public fun rememberSidebarState(collapsed: Boolean = false): SidebarState = remember { SidebarState(collapsed) }
