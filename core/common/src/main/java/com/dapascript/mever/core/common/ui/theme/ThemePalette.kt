package com.dapascript.mever.core.common.ui.theme

import androidx.annotation.Keep
import com.dapascript.mever.core.common.R

@Keep
enum class ThemePalette(
    val titleRes: Int,
    val isProOnly: Boolean
) {
    CLASSIC(
        titleRes = R.string.theme_palette_default,
        isProOnly = false
    ),
    Doodle(
        titleRes = R.string.icon_doodle,
        isProOnly = true
    )
}