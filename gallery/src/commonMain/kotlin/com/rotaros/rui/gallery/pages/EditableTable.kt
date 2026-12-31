package com.rotaros.rui.gallery.pages

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.components.BulkActionBar
import com.rotaros.rui.components.Button
import com.rotaros.rui.components.ButtonVariant
import com.rotaros.rui.components.Column
import com.rotaros.rui.components.ColumnEditor
import com.rotaros.rui.components.DataTable
import com.rotaros.rui.gallery.Page
import com.rotaros.rui.gallery.Stack

private data class Mod(
    val id: Int,
    val name: String,
    val order: String,
    val enabled: Boolean,
)

private val saved =
    listOf(
        Mod(1, "Super Structures", "1", true),
        Mod(2, "Dino Storage", "2", true),
        Mod(3, "Better Stacks", "3", false),
    )

private val columns =
    listOf<Column<Mod>>(
        Column("name", "Name", { it.name }, weight = 2f, editor = ColumnEditor.Text),
        Column("order", "Priority", { it.order }, weight = 1.6f, numeric = true, editor = ColumnEditor.Number),
        Column("enabled", "On", { it.enabled.toString() }, editor = ColumnEditor.Switch),
    )

private fun Mod.with(
    column: String,
    value: String,
): Mod =
    when (column) {
        "name" -> copy(name = value)
        "order" -> copy(order = value)
        else -> copy(enabled = value == "true")
    }

internal val editableTable =
    Page(
        "Editable DataTable",
        "Data",
        code = {
            "var rows by remember { mutableStateOf(listOf(\"Ada\", \"Grace\")) }\n" +
                "val columns = listOf<Column<String>>(\n" +
                "    Column(\"name\", \"Name\", { it }, editor = ColumnEditor.Text),\n" +
                ")\n\n" +
                "DataTable(\n" +
                "    rows,\n" +
                "    columns,\n" +
                "    key = { it },\n" +
                "    label = \"Members\",\n" +
                "    onCellChange = { row, _, value -> rows = rows.map { if (it == row) value else it } },\n" +
                "    onReorder = { from, to -> rows = rows.toMutableList().apply { add(to, removeAt(from)) } },\n" +
                ")"
        },
    ) {
        var rows by remember { mutableStateOf(saved) }
        val changes = saved.indices.count { saved[it] != rows[it] }
        Stack {
            DataTable(
                rows,
                columns,
                key = { it.id },
                label = "Mods",
                onCellChange = { row, column, value ->
                    rows = rows.map { if (it.id == row.id) it.with(column, value) else it }
                },
                onReorder = { from, to -> rows = rows.toMutableList().apply { add(to, removeAt(from)) } },
            )
            BulkActionBar(
                changes,
                { rows = saved },
                label = "Unsaved changes: $changes",
            ) {
                Button("Discard", { rows = saved }, variant = ButtonVariant.Outline)
            }
        }
    }
