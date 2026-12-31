package com.rotaros.rui.syntax

/** Beyond this many pairs of lines what differs is all removed and then all added, which stays quick. */
private const val MOST = 4_000_000L

public enum class DiffKind { Same, Added, Removed }

public data class DiffLine(
    val kind: DiffKind,
    val text: String,
    /** Its number in the new text, from 1; a removed line has none. */
    val number: Int? = null,
)

/** The lines of two texts as one list: what stayed, what was removed and what was added, in order. */
public fun diffLines(
    before: String,
    after: String,
): List<DiffLine> {
    val old = before.split('\n')
    val now = after.split('\n')
    var start = 0
    while (start < now.size && old.getOrNull(start) == now[start]) start++
    var end = 0
    while (end < old.size - start &&
        end < now.size - start &&
        old[old.lastIndex - end] == now[now.lastIndex - end]
    ) {
        end++
    }

    val a = old.subList(start, old.size - end)
    val b = now.subList(start, now.size - end)
    // The longest run of lines that both have, in order.
    val whole = a.size.toLong() * b.size <= MOST
    val longest = if (whole) Array(a.size + 1) { IntArray(b.size + 1) } else emptyArray()
    if (whole) {
        for (i in a.indices.reversed()) {
            for (j in b.indices.reversed()) {
                longest[i][j] =
                    if (a[i] == b[j]) longest[i + 1][j + 1] + 1 else maxOf(longest[i + 1][j], longest[i][j + 1])
            }
        }
    }

    return buildList {
        fun same(index: Int) = add(DiffLine(DiffKind.Same, now[index], index + 1))
        repeat(start) { same(it) }
        var i = 0
        var j = 0
        while (i < a.size || j < b.size) {
            if (whole && i < a.size && j < b.size && a[i] == b[j]) {
                same(start + j)
                i++
                j++
            } else if (i < a.size && (j >= b.size || !whole || longest[i + 1][j] >= longest[i][j + 1])) {
                add(DiffLine(DiffKind.Removed, a[i++]))
            } else {
                add(DiffLine(DiffKind.Added, b[j], start + j + 1))
                j++
            }
        }
        for (index in now.size - end until now.size) same(index)
    }
}

/** The numbers, from 1, of the lines of [after] that are not in [before] in the same order. */
public fun changedLines(
    before: String,
    after: String,
): Set<Int> = diffLines(before, after).filter { it.kind == DiffKind.Added }.mapNotNullTo(mutableSetOf()) { it.number }

/** The new text with the change that starts at [first] in [diff] taken back. */
public fun revertChange(
    diff: List<DiffLine>,
    first: Int,
): String {
    var last = first
    while (last < diff.size && diff[last].kind != DiffKind.Same) last++
    return diff
        .filterIndexed { index, line ->
            if (index in first until last) line.kind == DiffKind.Removed else line.kind != DiffKind.Removed
        }.joinToString("\n") { it.text }
}
