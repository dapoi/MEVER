package com.dapascript.mever.feature.setting.screen.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography

@Composable
fun MeverProBannerCard(
    isProActive: Boolean,
    onClickBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isProActive) {
        ActiveProBannerCard(
            onClickBanner = onClickBanner,
            modifier = modifier,
        )
    } else {
        UpgradeProBannerCard(
            onClickBanner = onClickBanner,
            modifier = modifier
        )
    }
}

@Composable
private fun UpgradeProBannerCard(
    onClickBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = colors.alwaysPurple
    val onAccent = colors.alwaysWhiteBlack
    val cardShape = RoundedCornerShape(Dp20)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent,
                        accent.copy(alpha = 0.84f)
                    )
                )
            )
            .border(
                width = Dp1,
                color = onAccent.copy(alpha = 0.18f),
                shape = cardShape
            )
            .clickable(onClick = onClickBanner)
    ) {
        // Subtle ambient glow & crown watermark
        Box(
            modifier = Modifier
                .align(TopEnd)
                .offset(x = 28.dp, y = (-24).dp)
                .size(116.dp)
                .clip(CircleShape)
                .background(onAccent.copy(alpha = 0.08f))
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
            contentDescription = null,
            tint = onAccent.copy(alpha = 0.09f),
            modifier = Modifier
                .align(TopEnd)
                .offset(x = 10.dp, y = 4.dp)
                .size(84.dp)
                .rotate(16f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dp16),
            verticalArrangement = spacedBy(Dp12)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = CenterVertically,
                horizontalArrangement = spacedBy(Dp12)
            ) {
                Box(
                    modifier = Modifier
                        .size(Dp40)
                        .clip(RoundedCornerShape(Dp12))
                        .background(onAccent.copy(alpha = 0.18f))
                        .border(
                            width = Dp1,
                            color = onAccent.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(Dp12)
                        ),
                    contentAlignment = Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
                        contentDescription = stringResource(R.string.mever_pro),
                        tint = onAccent,
                        modifier = Modifier.size(Dp20)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    Text(
                        text = stringResource(R.string.mever_pro),
                        style = typography.bodyBold1,
                        color = onAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.ultimage_experience),
                        style = typography.label2,
                        color = onAccent.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp20))
                        .background(onAccent)
                        .padding(horizontal = Dp14, vertical = Dp8),
                    contentAlignment = Center
                ) {
                    Text(
                        text = stringResource(R.string.upgrade),
                        style = typography.labelBold1,
                        color = accent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            HorizontalDivider(
                thickness = Dp1,
                color = onAccent.copy(alpha = 0.14f)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(Dp8),
                verticalArrangement = spacedBy(Dp6)
            ) {
                ProPerkChip(
                    iconRes = R.drawable.ic_no_ads,
                    label = stringResource(R.string.feature_no_ads),
                    tint = onAccent
                )
                ProPerkChip(
                    iconRes = R.drawable.ic_quick_download_notif,
                    label = stringResource(R.string.quick_download_notif_title),
                    tint = onAccent
                )
                ProPerkChip(
                    iconRes = R.drawable.ic_media_optimizer,
                    label = stringResource(R.string.feature_media_optimizer),
                    tint = onAccent
                )
                ProPerkChip(
                    iconRes = R.drawable.ic_art_gallery,
                    label = stringResource(R.string.feature_doodle_theme),
                    tint = onAccent
                )
            }
        }
    }
}

@Composable
private fun ActiveProBannerCard(
    onClickBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = colors.alwaysPurple
    val onAccent = colors.alwaysWhiteBlack
    val cardShape = RoundedCornerShape(Dp20)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.lightPurpleDarkGray)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accent.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                width = Dp1,
                color = accent.copy(alpha = 0.28f),
                shape = cardShape
            )
            .clickable(onClick = onClickBanner)
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
            contentDescription = null,
            tint = accent.copy(alpha = 0.06f),
            modifier = Modifier
                .align(TopEnd)
                .offset(x = 12.dp, y = (-4).dp)
                .size(72.dp)
                .rotate(16f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dp16, vertical = Dp14),
            verticalAlignment = CenterVertically,
            horizontalArrangement = spacedBy(Dp12)
        ) {
            Box(
                modifier = Modifier
                    .size(Dp40)
                    .clip(RoundedCornerShape(Dp12))
                    .background(accent),
                contentAlignment = Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
                    contentDescription = stringResource(R.string.mever_pro),
                    tint = onAccent,
                    modifier = Modifier.size(Dp20)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = spacedBy(Dp2)
            ) {
                Text(
                    text = stringResource(R.string.mever_pro),
                    style = typography.bodyBold1,
                    color = colors.blackWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.pro_membership_active),
                    style = typography.label2,
                    color = colors.blackWhite.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(Dp20))
                    .background(accent.copy(alpha = 0.14f))
                    .border(
                        width = Dp1,
                        color = accent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(Dp20)
                    )
                    .padding(horizontal = Dp12, vertical = Dp6),
                verticalAlignment = CenterVertically,
                horizontalArrangement = spacedBy(Dp6)
            ) {
                Box(
                    modifier = Modifier
                        .size(Dp6)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = stringResource(R.string.active),
                    style = typography.labelBold1,
                    color = accent,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun ProPerkChip(
    iconRes: Int,
    label: String,
    tint: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Dp10))
            .background(tint.copy(alpha = 0.14f))
            .padding(horizontal = Dp8, vertical = Dp4),
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(Dp4)
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(Dp12)
        )
        Text(
            text = label,
            style = typography.label3,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}