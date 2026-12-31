package com.rotaros.rui.syntax

private val comment = Regex("""^\s*[;#]""")
private val section = Regex("""^\s*\[.*]?\s*$""")
private val key = Regex("""^(\s*)([^=]+?)(\s*)=""")

// In a value: a text in quotes, the name of a field in a struct, a number, a yes or no, and the brackets.
private val value =
    Regex(
        """("(?:\\.|[^"\\])*"?)|([A-Za-z_][\w\[\]]*(?=\s*=))|(-?\b\d+(?:\.\d+)?\b)|(\b(?i:true|false)\b)|([(),=])""",
    )
private val valueKinds =
    listOf(TokenKind.Text, TokenKind.Function, TokenKind.Number, TokenKind.Keyword, TokenKind.Punctuation)

/** Sections, keys and values, also the structs in parentheses of Unreal ini files. */
public val IniGrammar: Grammar<Unit> =
    lineGrammar { line ->
        val match = key.find(line)
        when {
            comment.containsMatchIn(line) -> listOf(Token(0, line.length, TokenKind.Comment))
            section.matches(line) -> listOf(Token(0, line.length, TokenKind.Keyword))
            match == null -> emptyList()
            else -> {
                // Counted, as common code has no range of a group. The name follows the leading space.
                val start = match.groupValues[1].length
                val rest = match.value.length
                listOf(
                    Token(start, start + match.groupValues[2].length, TokenKind.Function),
                    Token(rest - 1, rest, TokenKind.Punctuation),
                ) + scan(value, line.substring(rest), valueKinds, rest)
            }
        }
    }

private val json =
    Regex(
        """("(?:\\.|[^"\\])*"(?=\s*:))|("(?:\\.|[^"\\])*"?)|(-?\b\d+(?:\.\d+)?(?:[eE][+-]?\d+)?\b)|(\b(?:true|false|null)\b)|([{}\[\],:])""",
    )
private val jsonKinds =
    listOf(TokenKind.Function, TokenKind.Text, TokenKind.Number, TokenKind.Keyword, TokenKind.Punctuation)

public val JsonGrammar: Grammar<Unit> = lineGrammar { scan(json, it, jsonKinds) }
