package com.rotaros.rui.gallery.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.DataTable

/** The screen of a [ShiftsComponent]: it only shows what the component holds, and passes on what is asked. */
@Composable
internal fun ShiftsContent(component: ShiftsComponent) {
    val data by component.data.collectAsState()
    val query by component.query.collectAsState()
    val selected by component.selected.collectAsState()

    DataTable(
        data = data,
        columns = shiftColumns,
        key = { it.id },
        label = "Shifts",
        query = query,
        onQueryChange = component::onQuery,
        selected = selected,
        onSelectedChange = component::onSelected,
        searchable = true,
        pageSizeOptions = listOf(5, 10, 25),
        onRetry = component::onRetry,
        actions = { Button("Remove", component::onRemove, variant = ButtonVariant.Outline) },
    )
}

/** The gallery has no component tree of its own, so this gives one component the life of the page. */
@Composable
internal fun ShiftsSample() {
    val lifecycle = remember { LifecycleRegistry() }
    val component = remember { ShiftsComponent(DefaultComponentContext(lifecycle), ::loadShifts) }
    DisposableEffect(lifecycle) {
        lifecycle.resume()
        onDispose { lifecycle.destroy() }
    }
    ShiftsContent(component)
}
