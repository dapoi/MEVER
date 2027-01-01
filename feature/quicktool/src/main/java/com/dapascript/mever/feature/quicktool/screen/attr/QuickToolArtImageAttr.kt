package com.dapascript.mever.feature.quicktool.screen.attr

import androidx.compose.foundation.shape.RoundedCornerShape
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8

internal object QuickToolArtImageAttr {
    val ArtworkCardShape = RoundedCornerShape(Dp16)
    val ArtworkImageTopShape = RoundedCornerShape(topStart = Dp16, topEnd = Dp16)
    val ArtworkDetailImageShape = RoundedCornerShape(Dp12)
    val ShimmerItemShape = RoundedCornerShape(Dp8)
    val HtmlTagRegex = Regex("<[^>]*>")
}
