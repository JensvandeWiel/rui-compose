package com.rotaros.rui.gallery.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.DataTable
import com.rotaros.rui.components.DataTableFilters
import com.rotaros.rui.components.Table
import com.rotaros.rui.components.TableColumn
import com.rotaros.rui.components.TableRow
import com.rotaros.rui.components.Text
import com.rotaros.rui.components.Tone
import com.rotaros.rui.components.rememberTableLoader
import com.rotaros.rui.components.rememberTableState
import com.rotaros.rui.gallery.Control
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.call
import com.rotaros.rui.gallery.table.ShiftsSample
import com.rotaros.rui.gallery.table.loadShifts
import com.rotaros.rui.gallery.table.shiftColumns
import com.rotaros.rui.gallery.table.shifts
import com.rotaros.rui.table.TableQuery
import com.rotaros.rui.theme.rem

private val searchable = Control.Flag("searchable", true)
private val selectable = Control.Flag("selectable", true)
private val marked = Control.Flag("rowTone")
private val bounded = Control.Flag("maxHeight")

private const val COLUMNS =
    "val rows = listOf(\"Ada\", \"Grace\")\n" +
        "val columns =\n" +
        "    listOf<Column<String>>(\n" +
        "        Column(\"name\", \"Name\", { it }, sortBy = { it }, filter = ColumnFilter.Text()),\n" +
        "    )\n"

private val table =
    Page(
        "DataTable",
        "Data",
        listOf(searchable, selectable, marked, bounded),
        code = {
            COLUMNS + "\n" +
                call(
                    "DataTable",
                    "rows",
                    "columns",
                    "key = { it }",
                    "label = \"Members\"",
                    "pageSize = 5",
                    it.argument(searchable),
                    it.argument(selectable),
                    "rowTone = { row -> if (row == \"Ada\") Tone.Warning else null }".takeIf { _ -> it[marked] },
                    "maxHeight = rem(12f)".takeIf { _ -> it[bounded] },
                )
        },
    ) {
        DataTable(
            shifts,
            shiftColumns,
            key = { it.id },
            label = "Shifts",
            pageSize = 5,
            searchable = it[searchable],
            selectable = it[selectable],
            actions = { Button("Remove", {}, variant = ButtonVariant.Outline) },
            rowTone = { row -> Tone.Warning.takeIf { _ -> it[marked] && shifts.indexOf(row) % 3 == 1 } },
            maxHeight = if (it[bounded]) rem(12f) else null,
        )
    }

private val server =
    Page(
        "DataTable from a server",
        "Data",
        code = {
            COLUMNS +
                "val state = rememberTableState<String>(TableQuery(pageSize = 25))\n" +
                "// Your request: it gets the query and returns one page.\n" +
                "val data = rememberTableData(state) { query -> query.applyTo(rows, columns.map { it.field }) }\n\n" +
                "DataTable(data, columns, key = { it }, label = \"Members\", state = state, searchable = true)"
        },
    ) {
        val state = rememberTableState<String>(TableQuery(pageSize = 5))
        val loader = rememberTableLoader(state, ::loadShifts)
        val data by loader.data.collectAsState()
        DataTable(
            data,
            shiftColumns,
            key = { it.id },
            label = "Shifts",
            state = state,
            searchable = true,
            onRetry = loader::reload,
        )
    }

private val decompose =
    Page(
        "DataTable with Decompose",
        "Data",
        code = {
            COLUMNS +
                "// In a component, these are a StateFlow<TableQuery> and a TableLoader.\n" +
                "// See ShiftsComponent.kt in the gallery.\n" +
                "var query by remember { mutableStateOf(TableQuery(pageSize = 5)) }\n\n" +
                "DataTable(\n" +
                "    TableData(rows, rows.size),\n" +
                "    columns,\n" +
                "    key = { it },\n" +
                "    label = \"Members\",\n" +
                "    query = query,\n" +
                "    onQueryChange = { query = it },\n" +
                ")"
        },
    ) { ShiftsSample() }

private val filters =
    Page(
        "DataTable with filter panel",
        "Data",
        code = {
            COLUMNS +
                "val state = rememberTableState<String>(TableQuery(pageSize = 5))\n\n" +
                "Row {\n" +
                "    DataTableFilters(columns, state)\n" +
                "    DataTable(rows, columns, key = { it }, label = \"Members\", state = state, filterRow = false)\n" +
                "}"
        },
    ) {
        val state = rememberTableState<String>(TableQuery(pageSize = 5))
        val narrow =
            with(LocalDensity.current) {
                LocalWindowInfo.current.containerSize.width
                    .toDp()
            } < rem(48f)
        Row(horizontalArrangement = Arrangement.spacedBy(rem(1f))) {
            // On a narrow screen the table has its own button for the filters.
            if (!narrow) DataTableFilters(shiftColumns, state, Modifier.width(rem(14f)))
            DataTable(
                shifts,
                shiftColumns,
                key = { it.id },
                label = "Shifts",
                modifier = Modifier.weight(1f),
                state = state,
                filterRow = false,
            )
        }
    }

private val plain =
    Page(
        "Table",
        "Data",
        code = {
            "val columns = listOf(TableColumn(\"Resource\", 2f), TableColumn(\"Factor\", numeric = true))\n\n" +
                "Table(\"Multipliers\", columns) {\n" +
                "    TableRow(Tone.Error) {\n" +
                "        TableCell { Text(\"Wood\") }\n" +
                "        TableCell { Text(\"2.0\") }\n" +
                "    }\n" +
                "}"
        },
    ) {
        val columns = listOf(TableColumn("Resource", 2f), TableColumn("Factor", numeric = true))
        Table("Multipliers", columns) {
            TableRow {
                TableCell { Text("Thatch") }
                TableCell { Text("1.0") }
            }
            TableRow(Tone.Error) {
                TableCell { Text("Wood") }
                TableCell { Text("2.0") }
            }
        }
    }

internal val tablePages = listOf(table, plain, editableTable, filters, server, decompose)
