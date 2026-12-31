package com.rotaros.rui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** One choice of a group, a select or a menu of choices. */
@Immutable
public data class Option<T>(
    val value: T,
    val label: String,
    val enabled: Boolean = true,
    val icon: ImageVector? = null,
    /** The heading it sits under, in a list that has them. */
    val group: String? = null,
    /** A line under a radio button or checkbox. */
    val hint: String? = null,
)
