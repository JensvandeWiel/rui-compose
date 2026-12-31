package com.rotaros.rui.theme

import androidx.compose.runtime.Immutable

/** The words of `LogView` and `Terminal`. A number goes where `%d` is. */
@Immutable
public data class LogLabels(
    val filter: String = "Filter",
    val onlyMatches: String = "Only matching lines",
    val timestamps: String = "Timestamps",
    val stampNone: String = "None",
    val stampCommands: String = "Commands",
    val stampReplies: String = "Replies",
    val stampBoth: String = "Commands and replies",
    val lines: String = "%d lines",
    val announce: String = "Announce new lines",
    val empty: String = "Nothing yet",
    val newLines: String = "%d new lines",
    val debug: String = "Debug",
    val info: String = "Info",
    val success: String = "Success",
    val warning: String = "Warning",
    val error: String = "Error",
    val command: String = "Command",
    val more: String = "More",
    val paste: String = "Paste",
    val clearLog: String = "Clear",
    val completions: String = "Completions",
    val waiting: String = "Waiting for a reply",
    val failed: String = "The command failed",
    val pasteTitle: String = "Paste %d lines?",
    val pasteRun: String = "Run %d commands",
    val pasteJoin: String = "Join into one line",
    val expanded: String = "Expanded",
    val collapsed: String = "Collapsed",
    val showChanges: String = "Show changes",
    val revert: String = "Revert",
    val added: String = "Added",
    val removed: String = "Removed",
    val unchanged: String = "%d unchanged lines",
    val pageSize: String = "Lines per page",
)

/** The words of `CodeEditor`. */
@Immutable
public data class EditorLabels(
    val problem: String = "1 problem",
    val problems: String = "%d problems",
    val line: String = "Line %d",
    val find: String = "Find",
    val replace: String = "Replace",
    val replaceOne: String = "Replace one",
    val replaceAll: String = "Replace all",
    val matchCase: String = "Match case",
    val goToLine: String = "Go to line",
    val go: String = "Go",
    val changed: String = "Changed lines: %d",
)

public val dutchLogLabels: LogLabels =
    LogLabels(
        filter = "Filteren",
        onlyMatches = "Alleen gevonden regels",
        timestamps = "Tijdstempels",
        stampNone = "Geen",
        stampCommands = "Opdrachten",
        stampReplies = "Antwoorden",
        stampBoth = "Opdrachten en antwoorden",
        lines = "%d regels",
        announce = "Nieuwe regels voorlezen",
        empty = "Nog niets",
        newLines = "%d nieuwe regels",
        debug = "Debug",
        info = "Info",
        success = "Gelukt",
        warning = "Waarschuwing",
        error = "Fout",
        command = "Opdracht",
        more = "Meer",
        paste = "Plakken",
        clearLog = "Leegmaken",
        completions = "Aanvullingen",
        waiting = "Wachten op antwoord",
        failed = "De opdracht is mislukt",
        pasteTitle = "%d regels plakken?",
        pasteRun = "%d opdrachten uitvoeren",
        pasteJoin = "Samenvoegen tot één regel",
        expanded = "Uitgeklapt",
        collapsed = "Ingeklapt",
        showChanges = "Wijzigingen tonen",
        revert = "Terugdraaien",
        added = "Toegevoegd",
        removed = "Verwijderd",
        unchanged = "%d ongewijzigde regels",
        pageSize = "Regels per pagina",
    )

public val dutchEditorLabels: EditorLabels =
    EditorLabels(
        problem = "1 probleem",
        problems = "%d problemen",
        line = "Regel %d",
        find = "Zoeken",
        replace = "Vervangen",
        replaceOne = "Eén vervangen",
        replaceAll = "Alles vervangen",
        matchCase = "Hoofdlettergevoelig",
        goToLine = "Ga naar regel",
        go = "Ga",
        changed = "Gewijzigde regels: %d",
    )

internal fun String.withNumber(number: Int): String = replace("%d", number.toString())
