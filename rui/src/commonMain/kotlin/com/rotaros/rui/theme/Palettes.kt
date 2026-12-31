package com.rotaros.rui.theme

private val backdrop = oklch(0f, 0f, 0f, alpha = 0.5f)

public fun lightColors(): RuiColors {
    return RuiColors(
        isDark = false,
        background = oklch(0.964f, 0.005f, 95f),
        surface = oklch(0.944f, 0.008f, 152f),
        surfaceRaised = oklch(1f, 0f, 0f),
        border = oklch(0.892f, 0.01f, 131f),
        borderStrong = oklch(0.607f, 0.037f, 173f),
        borderStrongOnTint = oklch(0.55f, 0.04f, 173f),
        foreground = oklch(0.173f, 0.013f, 178f),
        mutedForeground = oklch(0.452f, 0.023f, 167f),
        accent = oklch(0.478f, 0.109f, 56f),
        accentForeground = oklch(0.964f, 0.005f, 95f),
        accentDecor = oklch(0.596f, 0.101f, 86f),
        success = oklch(0.472f, 0.13f, 150f),
        warning = oklch(0.61f, 0.14f, 62f),
        warningForeground = oklch(0.173f, 0.013f, 178f),
        error = oklch(0.536f, 0.21f, 27f),
        successTint = oklch(0.945f, 0.065f, 150f),
        warningTint = oklch(0.945f, 0.045f, 75f),
        errorTint = oklch(0.93f, 0.036f, 22f),
        chart =
            listOf(
                oklch(0.47f, 0.102f, 70f),
                oklch(0.54f, 0.15f, 250f),
                oklch(0.47f, 0.15f, 355f),
                oklch(0.61f, 0.15f, 135f),
                oklch(0.47f, 0.15f, 300f),
                oklch(0.61f, 0.104f, 195f),
            ),
        codeKeyword = oklch(0.47f, 0.15f, 300f),
        codeString = oklch(0.47f, 0.11f, 150f),
        codeNumber = oklch(0.47f, 0.11f, 60f),
        codeFunction = oklch(0.47f, 0.13f, 250f),
        backdrop = backdrop,
        fieldTint = 0.12f,
    )
}

public fun darkColors(): RuiColors {
    val accent = oklch(0.783f, 0.101f, 82f)
    val raised = oklch(0.234f, 0.014f, 173f)
    val success = oklch(0.8f, 0.17f, 150f)
    val warning = oklch(0.8f, 0.162f, 70f)
    val error = oklch(0.71f, 0.182f, 25f)
    return RuiColors(
        isDark = true,
        background = oklch(0.173f, 0.013f, 178f),
        surface = oklch(0.198f, 0.016f, 174f),
        surfaceRaised = raised,
        border = oklch(0.281f, 0.023f, 173f),
        borderStrong = oklch(0.601f, 0.057f, 168f),
        borderStrongOnTint = oklch(0.601f, 0.057f, 168f),
        foreground = oklch(0.946f, 0.009f, 151f),
        mutedForeground = oklch(0.807f, 0.019f, 166f),
        accent = accent,
        accentForeground = oklch(0.173f, 0.013f, 178f),
        accentDecor = accent,
        success = success,
        warning = warning,
        warningForeground = raised,
        error = error,
        successTint = mix(success, 0.14f, raised),
        warningTint = mix(warning, 0.14f, raised),
        errorTint = mix(error, 0.14f, raised),
        chart =
            listOf(
                oklch(0.55f, 0.118f, 70f),
                oklch(0.69f, 0.15f, 250f),
                oklch(0.55f, 0.15f, 355f),
                oklch(0.69f, 0.15f, 135f),
                oklch(0.55f, 0.15f, 300f),
                oklch(0.69f, 0.116f, 195f),
            ),
        codeKeyword = oklch(0.78f, 0.15f, 300f),
        codeString = oklch(0.78f, 0.11f, 150f),
        codeNumber = oklch(0.78f, 0.11f, 60f),
        codeFunction = oklch(0.78f, 0.13f, 250f),
        backdrop = backdrop,
        fieldTint = 0.08f,
    )
}
