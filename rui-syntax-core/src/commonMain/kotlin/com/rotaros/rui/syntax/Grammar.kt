package com.rotaros.rui.syntax

public enum class TokenKind { Keyword, Text, Number, Function, Comment, Punctuation }

/** A coloured piece of a line, from [start] up to [end]. What no token covers is plain. */
public data class Token(
    val start: Int,
    val end: Int,
    val kind: TokenKind,
)

public data class Tokenized<S>(
    val tokens: List<Token>,
    val state: S,
)

/**
 * How a language is coloured, one line at a time. The state carries what runs on to the next line, such as an open
 * comment; it has to be a value that is not changed, only replaced.
 */
public interface Grammar<S> {
    public val initial: S

    public fun tokenize(
        line: String,
        state: S,
    ): Tokenized<S>
}

/** A grammar of a language in which every line stands alone. */
public fun lineGrammar(tokenize: (String) -> List<Token>): Grammar<Unit> =
    object : Grammar<Unit> {
        override val initial = Unit

        override fun tokenize(
            line: String,
            state: Unit,
        ) = Tokenized(tokenize(line), Unit)
    }

/** The tokens of each line of [text]. */
public fun <S> Grammar<S>.lines(text: String): List<List<Token>> {
    var state = initial
    return text.split('\n').map { line ->
        val result = tokenize(line, state)
        state = result.state
        result.tokens
    }
}

/** The matches of [pattern], whose groups have the kinds of [kinds] in order. */
internal fun scan(
    pattern: Regex,
    text: String,
    kinds: List<TokenKind>,
    offset: Int = 0,
): List<Token> =
    pattern.findAll(text).toList().mapNotNull { match ->
        val group = kinds.indices.firstOrNull { match.groups[it + 1] != null }
        if (group == null || match.value.isEmpty()) {
            null
        } else {
            Token(offset + match.range.first, offset + match.range.last + 1, kinds[group])
        }
    }
