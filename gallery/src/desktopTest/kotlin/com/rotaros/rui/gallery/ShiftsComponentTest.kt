package com.rotaros.rui.gallery

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import com.rotaros.rui.gallery.table.ShiftsComponent
import com.rotaros.rui.table.FilterValue
import com.rotaros.rui.table.TablePage
import com.rotaros.rui.table.TableQuery
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ShiftsComponentTest {
    private fun component(keeper: StateKeeperDispatcher) =
        ShiftsComponent(DefaultComponentContext(LifecycleRegistry(), stateKeeper = keeper)) { TablePage(emptyList()) }

    @Test
    fun queryAndSelectionComeBack() {
        val keeper = StateKeeperDispatcher()
        val first = component(keeper)
        val query =
            TableQuery(pageSize = 10)
                .searched("ada")
                .filtered("team", FilterValue.Choice("Support"))
                .filtered("day", FilterValue.Dates(from = LocalDate(2026, 3, 2)))
                .sortedBy("name")
                .paged(2)
        first.onQuery(query)
        first.onSelected(setOf("shift-1"))

        val second = component(StateKeeperDispatcher(keeper.save()))

        assertEquals(query, second.query.value)
        assertEquals(setOf("shift-1"), second.selected.value)
    }
}
