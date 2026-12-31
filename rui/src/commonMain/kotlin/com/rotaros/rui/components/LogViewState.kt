package com.rotaros.rui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.rotaros.rui.terminal.LogQuery

/** What a `LogView` or `Terminal` is searched by and whether it follows, for when you do not keep these. */
@Stable
public class LogViewState(
    query: LogQuery = LogQuery(),
    follow: Boolean = true,
) {
    public var query: LogQuery by mutableStateOf(query)
    public var follow: Boolean by mutableStateOf(follow)
}

@Composable
public fun rememberLogViewState(
    query: LogQuery = LogQuery(),
    follow: Boolean = true,
): LogViewState = remember { LogViewState(query, follow) }
