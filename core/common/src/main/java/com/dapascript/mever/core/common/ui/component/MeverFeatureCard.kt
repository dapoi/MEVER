package com.dapascript.mever.core.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.DpHalf
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.util.onCustomClick

@Composable
fun MeverFeatureCard(
    icon: Int,
    title: String,
    desc: String,
    cardColor: Color,
    modifier: Modifier = Modifier,
    maxLinesDesc: Int = Int.MAX_VALUE,
    titleStyle: TextStyle = typography.bodyBold3,
    descStyle: TextStyle = typography.label3,
    showProBadge: Boolean = false,
    onClick: () -> Unit
) {
    val isDarkMode = MeverThemeAttr.isDarkMode
    val isDoodle = MeverThemeAttr.isDoodle
    val glowColor = when {
        isDarkMode && isDoodle -> colors.blackWhite.copy(alpha = 0.05f)
        isDarkMode -> cardColor.copy(alpha = 0.22f)
        else -> cardColor.copy(alpha = 0.95f)
    }
    val iconBgColor = when {
        isDarkMode && isDoodle -> colors.blackWhite.copy(alpha = 0.08f)
        isDarkMode -> cardColor.copy(alpha = 0.16f)
        isDoodle -> colors.lightPurpleDarkGray
        else -> cardColor.copy(alpha = 0.5f)
    }

    Box(
        modifier = modifier
            .then(
                if (isDarkMode) Modifier
                else Modifier.border(
                    width = DpHalf,
                    color = if (isDoodle) colors.blackWhite.copy(alpha = 0.1f) else cardColor.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(Dp12)
                )
            )
            .background(
                color = colors.whiteDarkGray,
                shape = RoundedCornerShape(Dp12)
            )
            .clip(RoundedCornerShape(Dp12))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width / 2f, size.height),
                        radius = size.width * 0.8f
                    ),
                    center = Offset(size.width / 2f, size.height),
                    radius = size.width * 0.8f
                )
            }
            .onCustomClick { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dp16)
        ) {
            Box(
                modifier = Modifier
                    .size(Dp40)
                    .clip(RoundedCornerShape(Dp8))
                    .background(color = iconBgColor),
                contentAlignment = Center
            ) {
                MeverImage(
                    modifier = Modifier.size(Dp24),
                    source = icon,
                    colorFilter = if (isDoodle) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
                )
            }
            Spacer(modifier = Modifier.size(Dp12))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                style = titleStyle,
                maxLines = 1,
                overflow = Ellipsis,
                color = colors.blackWhite
            )
            Spacer(modifier = Modifier.size(Dp4))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = desc,
                style = descStyle,
                maxLines = maxLinesDesc,
                overflow = Ellipsis,
                color = colors.alwaysGray
            )
        }

        if (showProBadge) {
            MeverProBadge(
                modifier = Modifier.align(TopEnd),
                shape = RoundedCornerShape(bottomStart = Dp10),
                contentPadding = PaddingValues(horizontal = Dp8, vertical = Dp4)
            )
        }
    }
}