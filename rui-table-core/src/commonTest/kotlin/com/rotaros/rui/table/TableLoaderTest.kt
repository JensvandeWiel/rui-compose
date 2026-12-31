package com.rotaros.rui.table

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class TableLoaderTest {
    @Test
    fun waitsForTypingButNotForSorting() =
        runTest {
            val query = MutableStateFlow(TableQuery())
            val asked = mutableListOf<TableQuery>()
            TableLoader(backgroundScope, query) {
                asked += it
                TablePage(listOf(it.search))
            }
            runCurrent()
            query.value = query.value.searched("a")
            advanceTimeBy(200)
            query.value = query.value.searched("ab")
            advanceTimeBy(301)
            assertEquals(listOf("", "ab"), asked.map { it.search })
            query.value = query.value.sortedBy("name")
            runCurrent()
            assertEquals(3, asked.size)
        }

    @Test
    fun aNewerQueryReplacesASlowOne() =
        runTest {
            val query = MutableStateFlow(TableQuery())
            val loader =
                TableLoader(backgroundScope, query) {
                    delay(100L * (3 - it.page))
                    TablePage(listOf(it.page))
                }
            runCurrent()
            query.value = query.value.paged(2)
            advanceTimeBy(1000)
            assertEquals(listOf(2), loader.data.value.rows)
        }

    @Test
    fun keepsAFailureUntilReloaded() =
        runTest {
            var fail = true
            val loader =
                TableLoader(backgroundScope, MutableStateFlow(TableQuery())) {
                    if (fail) error("offline")
                    TablePage(listOf("ok"))
                }
            runCurrent()
            assertNotNull(loader.data.value.error)
            fail = false
            loader.reload()
            runCurrent()
            assertEquals(listOf("ok"), loader.data.value.rows)
        }
}
